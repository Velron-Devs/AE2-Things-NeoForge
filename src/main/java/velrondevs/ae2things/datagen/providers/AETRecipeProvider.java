package velrondevs.ae2things.datagen.providers;

import java.util.concurrent.CompletableFuture;

import velrondevs.ae2things.AE2Things;
import velrondevs.ae2things.item.AETItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

public class AETRecipeProvider extends RecipeProvider {

    private static final TagKey<Item> REDSTONE_DUSTS = TagKey.create(net.minecraft.core.registries.Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("c", "dusts/redstone"));

    public AETRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    private static ItemLike ae2(String path) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("ae2", path));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(AE2Things.MOD_ID, path);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AE2Things.ADVANCED_INSCRIBER_ITEM.get())
                .pattern("aba").pattern("cdc").pattern("aba")
                .define('a', Items.IRON_INGOT)
                .define('b', Items.HOPPER)
                .define('c', ae2("engineering_processor"))
                .define('d', ae2("inscriber"))
                .unlockedBy("has_inscriber", has(ae2("inscriber")))
                .save(output, id("blocks/advanced_inscriber"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AE2Things.CRYSTAL_GROWTH_ITEM.get())
                .pattern("aba").pattern("aca").pattern("ada")
                .define('a', ae2("growth_accelerator"))
                .define('b', Items.HOPPER)
                .define('c', Items.CHEST)
                .define('d', ae2("fluix_glass_cable"))
                .unlockedBy("has_growth_accelerator", has(ae2("growth_accelerator")))
                .save(output, id("blocks/crystal_growth"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AETItems.DISK_HOUSING.get())
                .pattern("aba").pattern("b b").pattern("cdc")
                .define('a', ae2("quartz_glass"))
                .define('b', REDSTONE_DUSTS)
                .define('c', Items.NETHERITE_INGOT)
                .define('d', Items.AMETHYST_SHARD)
                .unlockedBy("has_quartz_glass", has(ae2("quartz_glass")))
                .save(output, id("cells/disk_housing"));

        disk(output, AETItems.DISK_DRIVE_1K.get(), "1k", "cell_component_1k");
        disk(output, AETItems.DISK_DRIVE_4K.get(), "4k", "cell_component_4k");
        disk(output, AETItems.DISK_DRIVE_16K.get(), "16k", "cell_component_16k");
        disk(output, AETItems.DISK_DRIVE_64K.get(), "64k", "cell_component_64k");
        disk(output, AETItems.DISK_DRIVE_256K.get(), "256k", "cell_component_256k");
    }

    private void disk(RecipeOutput output, Item result, String size, String component) {
        // Receta de crafteo completa (sin carcasa).
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result)
                .pattern("aba").pattern("bcb").pattern("ded")
                .define('a', ae2("quartz_glass"))
                .define('b', REDSTONE_DUSTS)
                .define('c', ae2(component))
                .define('d', Items.NETHERITE_INGOT)
                .define('e', Items.AMETHYST_SHARD)
                .unlockedBy("has_" + component, has(ae2(component)))
                .save(output, id("cells/disk_drive_" + size));

        // Carcasa + componente.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result)
                .requires(AETItems.DISK_HOUSING.get())
                .requires(ae2(component))
                .unlockedBy("has_disk_housing", has(AETItems.DISK_HOUSING.get()))
                .save(output, id("cells/disk_drive_" + size + "_storage"));
    }
}
