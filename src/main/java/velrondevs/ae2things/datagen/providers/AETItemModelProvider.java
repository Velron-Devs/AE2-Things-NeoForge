package velrondevs.ae2things.datagen.providers;

import velrondevs.ae2things.AE2Things;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class AETItemModelProvider extends ItemModelProvider {

    public AETItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, AE2Things.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // Bloques: el modelo del item es el modelo del bloque apagado.
        withExistingParent("advanced_inscriber", modLoc("block/advanced_inscriber"));
        withExistingParent("crystal_growth", modLoc("block/crystal_growth"));

        // Carcasa del disco.
        singleTexture("disk_housing", mcLoc("item/generated"), "layer0", modLoc("item/disk_housing"));

        // Discos con el LED de las celdas de AE2.
        for (String size : new String[] { "1k", "4k", "16k", "64k", "256k" }) {
            singleTexture("disk_drive_" + size, mcLoc("item/generated"), "layer0", modLoc("item/disk_drive_" + size))
                    .texture("layer1", ResourceLocation.fromNamespaceAndPath("ae2", "item/storage_cell_led"));
        }
    }
}
