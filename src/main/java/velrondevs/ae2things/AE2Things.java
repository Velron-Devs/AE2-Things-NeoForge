package velrondevs.ae2things;

import java.util.function.Supplier;

import com.mojang.serialization.Codec;

import velrondevs.ae2things.block.BlockAdvancedInscriber;
import velrondevs.ae2things.block.BlockCrystalGrowth;
import velrondevs.ae2things.block.entity.BEAdvancedInscriber;
import velrondevs.ae2things.block.entity.BECrystalGrowth;
import velrondevs.ae2things.client.AE2ThingsClient;
import velrondevs.ae2things.command.Command;
import velrondevs.ae2things.gui.advancedInscriber.AdvancedInscriberMenu;
import velrondevs.ae2things.gui.crystalGrowth.CrystalGrowthMenu;
import velrondevs.ae2things.item.AETItems;
import velrondevs.ae2things.storage.DISKCellHandler;
import velrondevs.ae2things.util.StorageManager;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import appeng.api.AECapabilities;
import appeng.api.storage.StorageCells;
import appeng.api.upgrades.Upgrades;
import appeng.block.AEBaseBlock;
import appeng.blockentity.AEBaseBlockEntity;
import appeng.blockentity.AEBaseInvBlockEntity;
import appeng.blockentity.powersink.AEBasePoweredBlockEntity;
import appeng.core.definitions.AEItems;

@Mod(AE2Things.MOD_ID)
public class AE2Things {

    public static final String MOD_ID = "ae2things";

    public static StorageManager STORAGE_INSTANCE = new StorageManager();

    // @formatter:off
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister
            .create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister
            .create(Registries.CREATIVE_MODE_TAB, MOD_ID);
    public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister
            .createDataComponents(Registries.DATA_COMPONENT_TYPE, MOD_ID);

    /** UUID of the DISK storage inside the world's {@link StorageManager}. */
    public static final Supplier<DataComponentType<java.util.UUID>> DISK_UUID = DATA_COMPONENTS
            .registerComponentType("disk_uuid", builder -> builder
                    .persistent(UUIDUtil.CODEC)
                    .networkSynchronized(UUIDUtil.STREAM_CODEC));
    /** Number of items stored in the DISK, cached on the stack so clients can show the LED / tooltip. */
    public static final Supplier<DataComponentType<Long>> DISK_ITEM_COUNT = DATA_COMPONENTS
            .registerComponentType("disk_item_count", builder -> builder
                    .persistent(Codec.LONG)
                    .networkSynchronized(ByteBufCodecs.VAR_LONG));

    public static final DeferredBlock<BlockAdvancedInscriber> ADVANCED_INSCRIBER = BLOCKS.register(
            "advanced_inscriber",
            () -> new BlockAdvancedInscriber(
                    AEBaseBlock.metalProps().destroyTime(4f).requiresCorrectToolForDrops()));
    public static final DeferredBlock<BlockCrystalGrowth> CRYSTAL_GROWTH = BLOCKS.register("crystal_growth",
            () -> new BlockCrystalGrowth(
                    AEBaseBlock.metalProps().destroyTime(4f).requiresCorrectToolForDrops()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BEAdvancedInscriber>> ADVANCED_INSCRIBER_BE = BLOCK_ENTITIES
            .register("advanced_inscriber_be",
                    () -> BlockEntityType.Builder.of(BEAdvancedInscriber::new, ADVANCED_INSCRIBER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BECrystalGrowth>> CRYSTAL_GROWTH_BE = BLOCK_ENTITIES
            .register("crystal_growth_be",
                    () -> BlockEntityType.Builder.of(BECrystalGrowth::new, CRYSTAL_GROWTH.get()).build(null));

    public static final DeferredItem<BlockItem> ADVANCED_INSCRIBER_ITEM = ITEMS
            .registerSimpleBlockItem(ADVANCED_INSCRIBER);
    public static final DeferredItem<BlockItem> CRYSTAL_GROWTH_ITEM = ITEMS.registerSimpleBlockItem(CRYSTAL_GROWTH);

    public static final Supplier<MenuType<AdvancedInscriberMenu>> ADVANCED_INSCRIBER_MENU = MENUS
            .register("advanced_inscriber", () -> AdvancedInscriberMenu.ADVANCED_INSCRIBER_SHT);
    public static final Supplier<MenuType<CrystalGrowthMenu>> CRYSTAL_GROWTH_MENU = MENUS
            .register("crystal_growth", () -> CrystalGrowthMenu.CRYSTAL_GROWTH_SHT);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ITEM_GROUP = CREATIVE_TABS.register(
            "item_group",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.ae2things.item_group"))
                    .icon(() -> new ItemStack(AETItems.DISK_HOUSING.get()))
                    .displayItems((parameters, output) -> {
                        for (var item : BuiltInRegistries.ITEM) {
                            if (BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(MOD_ID)) {
                                output.accept(item);
                            }
                        }
                    })
                    .build());
    // @formatter:on

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public AE2Things(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        ITEMS.register(modEventBus);
        MENUS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);

        AETItems.init();

        modEventBus.addListener(AE2Things::commonSetup);
        modEventBus.addListener(AE2Things::registerCapabilities);

        NeoForge.EVENT_BUS.addListener(Command::commandRegister);
        NeoForge.EVENT_BUS.addListener(AE2Things::serverStarted);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            AE2ThingsClient.init(modEventBus);
        }
    }

    public static void commonSetup(FMLCommonSetupEvent event) {
        AETItems.commonSetup();

        StorageCells.addCellHandler(DISKCellHandler.INSTANCE);

        event.enqueueWork(() -> {
            var disksText = "text.ae2things.disk_drives";

            for (var cell : AETItems.DISK_DRIVES) {
                Upgrades.add(AEItems.FUZZY_CARD, cell.get(), 1, disksText);
                Upgrades.add(AEItems.INVERTER_CARD, cell.get(), 1, disksText);
            }

            Upgrades.add(AEItems.SPEED_CARD, ADVANCED_INSCRIBER.get(), 5);
            Upgrades.add(AEItems.SPEED_CARD, CRYSTAL_GROWTH.get(), 3);

            ADVANCED_INSCRIBER.get().setBlockEntity(BEAdvancedInscriber.class, ADVANCED_INSCRIBER_BE.get(), null,
                    null);
            CRYSTAL_GROWTH.get().setBlockEntity(BECrystalGrowth.class, CRYSTAL_GROWTH_BE.get(), null, null);

            AEBaseBlockEntity.registerBlockEntityItem(ADVANCED_INSCRIBER_BE.get(), ADVANCED_INSCRIBER_ITEM.get());
            AEBaseBlockEntity.registerBlockEntityItem(CRYSTAL_GROWTH_BE.get(), CRYSTAL_GROWTH_ITEM.get());
        });
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ADVANCED_INSCRIBER_BE.get(),
                AEBaseInvBlockEntity::getExposedItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CRYSTAL_GROWTH_BE.get(),
                AEBaseInvBlockEntity::getExposedItemHandler);

        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ADVANCED_INSCRIBER_BE.get(),
                AEBasePoweredBlockEntity::getEnergyStorage);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CRYSTAL_GROWTH_BE.get(),
                AEBasePoweredBlockEntity::getEnergyStorage);

        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, ADVANCED_INSCRIBER_BE.get(),
                (be, context) -> be);
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, CRYSTAL_GROWTH_BE.get(),
                (be, context) -> be);
    }

    public static void serverStarted(ServerStartedEvent event) {
        STORAGE_INSTANCE = StorageManager.getInstance(event.getServer());
    }
}
