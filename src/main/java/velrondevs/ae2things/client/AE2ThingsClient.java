package velrondevs.ae2things.client;

import velrondevs.ae2things.AE2Things;
import velrondevs.ae2things.gui.advancedInscriber.AdvancedInscriberRootPanel;
import velrondevs.ae2things.gui.crystalGrowth.CrystalGrowthRootPanel;
import velrondevs.ae2things.item.AETItems;
import velrondevs.ae2things.item.DISKDrive;

import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.FastColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import appeng.init.client.InitScreens;

public class AE2ThingsClient {

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(AE2ThingsClient::registerScreens);
        modEventBus.addListener(AE2ThingsClient::registerItemColors);
        modEventBus.addListener(AE2ThingsClient::registerAdditionalModels);
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        InitScreens.register(event, AE2Things.ADVANCED_INSCRIBER_MENU.get(), AdvancedInscriberRootPanel::new,
                "/screens/advanced_inscriber.json");
        InitScreens.register(event, AE2Things.CRYSTAL_GROWTH_MENU.get(), CrystalGrowthRootPanel::new,
                "/screens/crystal_growth.json");
    }

    private static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        // AE2 makes all item colors opaque, since 1.21 the alpha channel is honored when tinting
        ItemColor color = (stack, tintIndex) -> FastColor.ARGB32.opaque(DISKDrive.getColor(stack, tintIndex));
        event.register(color, AETItems.DISK_DRIVE_1K.get(), AETItems.DISK_DRIVE_4K.get(),
                AETItems.DISK_DRIVE_16K.get(), AETItems.DISK_DRIVE_64K.get(), AETItems.DISK_DRIVE_256K.get());
    }

    private static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        for (var model : AETItems.CELL_MODELS) {
            event.register(ModelResourceLocation.standalone(model));
        }
    }
}
