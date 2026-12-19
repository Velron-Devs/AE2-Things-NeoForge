package velrondevs.ae2things.block.entity;

import java.util.EnumSet;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import velrondevs.ae2things.AE2Things;
import velrondevs.ae2things.inventory.CrystalGrowthSlot;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.inventories.ISegmentedInventory;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGridNode;
import appeng.api.networking.energy.IEnergyService;
import appeng.api.networking.energy.IEnergySource;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.MEStorage;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.blockentity.grid.AENetworkedPoweredBlockEntity;
import appeng.core.definitions.AEItems;
import appeng.me.helpers.MachineSource;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.FilteredInternalInventory;
import appeng.util.inv.filter.IAEItemFilter;

/**
 * Crystal Growth Chamber. AE2 no longer has crystal seeds since 1.20, so the chamber only crafts fluix dust out of
 * redstone, quartz and charged certus quartz, and pushes everything else it holds into the ME network.
 */
public class BECrystalGrowth extends AENetworkedPoweredBlockEntity implements IGridTickable, IUpgradeableObject {

    private final AppEngInternalInventory inventory = new AppEngInternalInventory(this, 27);
    private final InternalInventory extInventory;

    private final IUpgradeInventory upgrades;

    private boolean isWorking;

    public BECrystalGrowth(BlockPos pos, BlockState state) {
        super(AE2Things.CRYSTAL_GROWTH_BE.get(), pos, state);
        upgrades = UpgradeInventories.forMachine(AE2Things.CRYSTAL_GROWTH.get(), 3, this::saveChanges);

        var filter = new FilteredInventory();
        this.extInventory = new FilteredInternalInventory(inventory, filter);

        this.getMainNode()
                .setIdlePowerUsage(0)
                .addService(IGridTickable.class, this);
        this.setInternalMaxPower(1600);
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(1, 20, !this.hasWork() && inventory.isEmpty());
    }

    public boolean isWorking() {
        return isWorking;
    }

    public boolean hasWork() {
        return hasFluixIngredients();
    }

    private boolean hasFluixIngredients() {
        boolean hasRedstone = inventory.simulateRemove(1, new ItemStack(Items.REDSTONE), null).getCount() == 1;
        boolean hasChargedCertus = inventory
                .simulateRemove(1, new ItemStack(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED.asItem()), null)
                .getCount() == 1;
        boolean hasQuartz = inventory.simulateRemove(1, new ItemStack(Items.QUARTZ), null).getCount() == 1;

        return hasRedstone && hasChargedCertus && hasQuartz;
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        if (hasWork()) {
            final int speedFactor = 1 + this.upgrades.getInstalledUpgrades(AEItems.SPEED_CARD);
            final IEnergyService[] eg = new IEnergyService[1];
            IEnergySource src = this;
            getMainNode().ifPresent(iGrid -> {
                eg[0] = iGrid.getEnergyService();
            });
            if (eg[0] == null) {
                return TickRateModulation.IDLE;
            }
            final int powerConsumption = 10 * speedFactor;
            final double powerThreshold = powerConsumption - 0.01;
            double powerReq = this.extractAEPower(powerConsumption, Actionable.SIMULATE, PowerMultiplier.CONFIG);
            if (powerReq <= powerThreshold) {
                src = eg[0];
                powerReq = eg[0].extractAEPower(powerConsumption, Actionable.SIMULATE, PowerMultiplier.CONFIG);
            }

            if (powerReq > powerThreshold) {
                if (!isWorking()) {
                    isWorking = true;
                    markForUpdate();
                }
                src.extractAEPower(powerConsumption, Actionable.MODULATE, PowerMultiplier.CONFIG);
            } else {
                if (isWorking()) {
                    isWorking = false;
                    this.markForUpdate();
                }
                return TickRateModulation.IDLE;
            }

            if (hasFluixIngredients() && inventory.simulateAdd(new ItemStack(AEItems.FLUIX_DUST, 2)).isEmpty()) {
                inventory.removeItems(1, new ItemStack(Items.REDSTONE), null);
                inventory.removeItems(1, new ItemStack(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED.asItem()), null);
                inventory.removeItems(1, new ItemStack(Items.QUARTZ), null);

                inventory.addItems(new ItemStack(AEItems.FLUIX_DUST, 2));
                this.saveChanges();
            }
            if (!hasFluixIngredients()) {
                isWorking = false;
                markForUpdate();
            }
        }
        if (!inventory.isEmpty()) {
            MEStorage gridStorage = getMainNode().getGrid().getStorageService().getInventory();
            for (ItemStack stack : inventory) {
                if (stack.isEmpty())
                    continue;
                if (!FilteredInventory.canTransfer(stack.getItem())) {
                    AEItemKey item = AEItemKey.of(stack);
                    long inserted = gridStorage.insert(item, stack.getCount(), Actionable.MODULATE,
                            new MachineSource(this));
                    stack.shrink((int) inserted);
                }
            }
        }
        return hasWork() ? TickRateModulation.URGENT
                : !inventory.isEmpty() ? TickRateModulation.SLOWER : TickRateModulation.SLEEP;
    }

    @Override
    protected boolean readFromStream(RegistryFriendlyByteBuf data) {
        var c = super.readFromStream(data);

        for (int i = 0; i < this.inventory.size(); i++) {
            this.inventory.setItemDirect(i, ItemStack.OPTIONAL_STREAM_CODEC.decode(data));
        }

        return c;
    }

    @Override
    protected void writeToStream(RegistryFriendlyByteBuf data) {
        super.writeToStream(data);

        for (int i = 0; i < this.inventory.size(); i++) {
            ItemStack.OPTIONAL_STREAM_CODEC.encode(data, inventory.getStackInSlot(i));
        }
    }

    @Nullable
    @Override
    public InternalInventory getSubInventory(Identifier id) {
        if (id.equals(ISegmentedInventory.STORAGE)) {
            return this.getInternalInventory();
        } else if (id.equals(ISegmentedInventory.UPGRADES)) {
            return this.upgrades;
        }

        return super.getSubInventory(id);
    }

    @Override
    public void saveAdditional(ValueOutput data) {
        super.saveAdditional(data);
        this.upgrades.writeToNBT(data, "upgrades");
        data.putBoolean("working", isWorking);
    }

    @Override
    public void loadTag(ValueInput data) {
        super.loadTag(data);
        this.upgrades.readFromNBT(data, "upgrades");
        this.isWorking = data.getBooleanOr("working", false);
    }

    @Override
    public void clearContent() {
        super.clearContent();
        upgrades.clear();
    }

    @Override
    public void addAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops) {
        super.addAdditionalDrops(level, pos, drops);

        for (var upgrade : upgrades) {
            drops.add(upgrade);
        }
    }

    @Override
    public InternalInventory getInternalInventory() {
        return inventory;
    }

    @Override
    protected InternalInventory getExposedInventoryForSide(Direction side) {
        return extInventory;
    }

    @Override
    public void onChangeInventory(AppEngInternalInventory inv, int slot) {
        this.markForUpdate();
        getMainNode().ifPresent((grid, node) -> grid.getTickManager().wakeDevice(node));
    }

    @Override
    public IUpgradeInventory getUpgrades() {
        return upgrades;
    }

    public class FilteredInventory implements IAEItemFilter {
        public static boolean canTransfer(Item item) {
            return CrystalGrowthSlot.validItems.contains(item);
        }

        @Override
        public boolean allowExtract(InternalInventory inv, int slot, int amount) {
            return !canTransfer(inv.getStackInSlot(slot).getItem());
        }

        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return canTransfer(stack.getItem());
        }
    }
}
