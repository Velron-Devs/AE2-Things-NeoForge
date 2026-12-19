package velrondevs.ae2things.mixin;

import java.util.UUID;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import velrondevs.ae2things.AE2Things;
import velrondevs.ae2things.storage.DISKCellInventory;
import velrondevs.ae2things.util.DataStorage;

import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Middle-clicking (creative clone) a DISK that has a storage UUID must produce an independent copy of its contents
 * under a new UUID, instead of a second stack pointing to the same storage.
 */
@Mixin(AbstractContainerMenu.class)
public abstract class CursedInternalSlotMixin {

    @Final
    @Shadow
    public NonNullList<Slot> slots;

    @Shadow
    public abstract ItemStack getCarried();

    @Shadow
    public abstract void setCarried(ItemStack stack);

    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    private void ae2things$cloneDisk(int slotIndex, int button, ContainerInput containerInput, Player player,
            CallbackInfo ci) {
        if (containerInput != ContainerInput.CLONE || !player.hasInfiniteMaterials() || !this.getCarried().isEmpty()
                || slotIndex < 0 || slotIndex >= this.slots.size()) {
            return;
        }

        // The DISK storage only exists on the server; the client keeps vanilla behavior and gets corrected by the
        // carried-stack sync the server sends afterwards.
        if (player.level().isClientSide()) {
            return;
        }

        ItemStack slotStack = this.slots.get(slotIndex).getItem();
        if (!DISKCellInventory.hasDiskUUID(slotStack)) {
            return;
        }

        UUID oldId = slotStack.get(AE2Things.DISK_UUID.get());
        if (oldId == null) {
            return;
        }

        DataStorage storage = AE2Things.STORAGE_INSTANCE.getOrCreateDisk(oldId);
        // Deep copy so the new disk does not share the ListTag / array with the original one
        DataStorage copy = new DataStorage(storage.stackKeys.copy(), storage.stackAmounts.clone(),
                storage.itemCount);

        UUID newId = UUID.randomUUID();
        AE2Things.STORAGE_INSTANCE.updateDisk(newId, copy);

        ItemStack newStack = slotStack.copyWithCount(slotStack.getMaxStackSize());
        newStack.set(AE2Things.DISK_UUID.get(), newId);
        newStack.set(AE2Things.DISK_ITEM_COUNT.get(), storage.itemCount);

        this.setCarried(newStack);
        ci.cancel();
    }
}
