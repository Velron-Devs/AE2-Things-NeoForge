package velrondevs.ae2things.compat;

import velrondevs.ae2things.AE2Things;
import velrondevs.ae2things.gui.advancedInscriber.AdvancedInscriberRootPanel;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;

/**
 * JEI plugin: makes the Advanced Inscriber a catalyst of the AE2 inscriber recipe category (if some mod registers a
 * category with that id; AE2 itself only ships REI/EMI categories since 1.21).
 */
@JeiPlugin
public class JEI implements IModPlugin {
    private static final ResourceLocation INSCRIBER_ID = ResourceLocation.fromNamespaceAndPath("ae2", "inscriber");

    @Override
    public ResourceLocation getPluginUid() {
        return AE2Things.id("plugin");
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        IJeiHelpers helpers = registration.getJeiHelpers();
        helpers.getRecipeType(INSCRIBER_ID).ifPresent(
                type -> registration.addRecipeCatalyst(new ItemStack(AE2Things.ADVANCED_INSCRIBER_ITEM.get()), type));
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        IJeiHelpers helpers = registration.getJeiHelpers();
        helpers.getRecipeType(INSCRIBER_ID).ifPresent(
                type -> registration.addRecipeClickArea(AdvancedInscriberRootPanel.class, 82, 39, 26, 16, type));
    }
}
