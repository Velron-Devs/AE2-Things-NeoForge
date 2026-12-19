package velrondevs.ae2things.gui.advancedInscriber;

import velrondevs.ae2things.block.entity.BEAdvancedInscriber;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import appeng.api.inventories.InternalInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.blockentity.misc.InscriberRecipes;
import appeng.client.gui.Icon;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.ItemDefinition;
import appeng.menu.SlotSemantics;
import appeng.menu.guisync.GuiSync;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.implementations.UpgradeableMenu;
import appeng.menu.interfaces.IProgressProvider;
import appeng.menu.slot.AppEngSlot;
import appeng.menu.slot.OutputSlot;

public class AdvancedInscriberMenu extends UpgradeableMenu<BEAdvancedInscriber>
        implements IProgressProvider, IUpgradeableObject {

    public static final MenuType<AdvancedInscriberMenu> ADVANCED_INSCRIBER_SHT = MenuTypeBuilder
            .create(AdvancedInscriberMenu::new, BEAdvancedInscriber.class)
            .buildUnregistered(velrondevs.ae2things.AE2Things.id("advanced_inscriber"));

    private final InternalInventory inventory;
    private final Level world;

    private final Slot top;
    private final Slot middle;
    private final Slot bottom;

    @GuiSync(2)
    public int maxProcessingTime = -1;

    @GuiSync(3)
    public int processingTime = -1;

    public AdvancedInscriberMenu(int syncId, Inventory playerInventory, BEAdvancedInscriber advancedInscriber) {
        super(ADVANCED_INSCRIBER_SHT, syncId, playerInventory, advancedInscriber);
        world = playerInventory.player.level();
        inventory = advancedInscriber.getInternalInventory();

        var top = new AppEngSlot(inventory, 0);
        top.setIcon(Icon.BACKGROUND_PLATE);
        this.top = this.addSlot(top, SlotSemantics.INSCRIBER_PLATE_TOP);

        var bottom = new AppEngSlot(inventory, 1);
        bottom.setIcon(Icon.BACKGROUND_PLATE);
        this.bottom = this.addSlot(bottom, SlotSemantics.INSCRIBER_PLATE_BOTTOM);

        var middle = new AppEngSlot(inventory, 2);
        middle.setIcon(Icon.BACKGROUND_INGOT);
        this.middle = this.addSlot(middle, SlotSemantics.MACHINE_INPUT);

        var output = new OutputSlot(inventory, 3, null);
        this.addSlot(output, SlotSemantics.MACHINE_OUTPUT);
    }

    @Override
    protected void standardDetectAndSendChanges() {
        if (isServerSide()) {
            this.maxProcessingTime = getHost().getMaxProcessingTime();
            this.processingTime = getHost().getProcessingTime();
        }
        super.standardDetectAndSendChanges();
    }

    @Override
    public boolean isValidForSlot(Slot s, ItemStack is) {
        final ItemStack top = inventory.getStackInSlot(0);
        final ItemStack bot = inventory.getStackInSlot(1);

        if (s == this.middle) {
            ItemDefinition<?> press = AEItems.NAME_PRESS;
            if (press.is(top) || press.is(bot)) {
                return !press.is(is);
            }

            return InscriberRecipes.findRecipe(world, is, top, bot, false) != null;
        } else if (s == this.top && !bot.isEmpty() || s == this.bottom && !top.isEmpty()) {
            ItemStack otherSlot;
            if (s == this.top) {
                otherSlot = this.bottom.getItem();
            } else {
                otherSlot = this.top.getItem();
            }

            // name presses
            ItemDefinition<?> namePress = AEItems.NAME_PRESS;
            if (namePress.is(otherSlot)) {
                return namePress.is(is);
            }

            // everything else
            // test for a partial recipe match (ignoring the middle slot)
            return InscriberRecipes.isValidOptionalIngredientCombination(world, is, otherSlot);
        }
        return true;
    }

    @Override
    public int getCurrentProgress() {
        return processingTime;
    }

    @Override
    public int getMaxProgress() {
        return this.maxProcessingTime;
    }
}
