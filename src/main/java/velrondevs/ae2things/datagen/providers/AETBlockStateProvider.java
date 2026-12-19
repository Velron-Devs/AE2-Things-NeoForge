package velrondevs.ae2things.datagen.providers;

import velrondevs.ae2things.AE2Things;
import velrondevs.ae2things.block.BlockAdvancedInscriber;
import velrondevs.ae2things.block.BlockCrystalGrowth;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class AETBlockStateProvider extends BlockStateProvider {

    private static final String[] CELL_SIZES = { "1k", "4k", "16k", "64k", "256k" };

    public AETBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, AE2Things.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        workingBlock(AE2Things.ADVANCED_INSCRIBER.get(), "advanced_inscriber", BlockAdvancedInscriber.WORKING);
        workingBlock(AE2Things.CRYSTAL_GROWTH.get(), "crystal_growth", BlockCrystalGrowth.WORKING);

        // Modelos de celda que AE2 pinta dentro del ME Drive.
        for (String size : CELL_SIZES) {
            models().withExistingParent("block/drive/cells/disk_" + size,
                    ResourceLocation.fromNamespaceAndPath("ae2", "block/drive/cells/" + size + "_item_cell"))
                    .texture("particle", modLoc("block/drive/drive_cells"))
                    .texture("cell", modLoc("block/drive/drive_cells"));
        }
    }

    private void workingBlock(Block block, String name,
            net.minecraft.world.level.block.state.properties.BooleanProperty working) {
        ModelFile off = models().cubeColumn(name, modLoc("block/" + name + "/side_off"),
                modLoc("block/" + name + "/top"));
        ModelFile on = models().cubeColumn(name + "_on", modLoc("block/" + name + "/side_on"),
                modLoc("block/" + name + "/top"));
        getVariantBuilder(block)
                .partialState().with(working, false).modelForState().modelFile(off).addModel()
                .partialState().with(working, true).modelForState().modelFile(on).addModel();
    }
}
