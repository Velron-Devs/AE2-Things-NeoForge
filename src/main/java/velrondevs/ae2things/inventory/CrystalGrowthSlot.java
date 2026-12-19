package velrondevs.ae2things.inventory;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import appeng.api.inventories.InternalInventory;
import appeng.core.definitions.AEItems;
import appeng.menu.slot.AppEngSlot;

public class CrystalGrowthSlot extends AppEngSlot {

    public static Set<Item> validItems = new HashSet<>(
            List.of(Items.REDSTONE, Items.QUARTZ, AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED.asItem()));

    public CrystalGrowthSlot(InternalInventory inv, int invSlot) {
        super(inv, invSlot);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (!this.getMenu().isValidForSlot(this, stack))
            return false;

        if (stack.isEmpty())
            return false;

        if (!super.mayPlace(stack))
            return false;

        return validItems.contains(stack.getItem());
    }
}
