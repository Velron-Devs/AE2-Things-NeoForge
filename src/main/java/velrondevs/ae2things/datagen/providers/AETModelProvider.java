package velrondevs.ae2things.datagen.providers;

import java.util.Optional;

import velrondevs.ae2things.AE2Things;
import velrondevs.ae2things.block.BlockAdvancedInscriber;
import velrondevs.ae2things.block.BlockCrystalGrowth;
import velrondevs.ae2things.client.DiskCellStateTintSource;
import velrondevs.ae2things.item.AETItems;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import static net.minecraft.client.data.models.BlockModelGenerators.plainVariant;

/** Genera blockstates, modelos y definiciones de item ({@code assets/ae2things/items}). */
public class AETModelProvider extends ModelProvider {

    private static final TextureSlot CELL = TextureSlot.create("cell");
    private static final String[] CELL_SIZES = { "1k", "4k", "16k", "64k", "256k" };

    public AETModelProvider(PackOutput output) {
        super(output, AE2Things.MOD_ID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        workingBlock(blockModels, AE2Things.ADVANCED_INSCRIBER.get(), "advanced_inscriber",
                BlockAdvancedInscriber.WORKING);
        workingBlock(blockModels, AE2Things.CRYSTAL_GROWTH.get(), "crystal_growth", BlockCrystalGrowth.WORKING);

        // Carcasa del disco.
        itemModels.generateFlatItem(AETItems.DISK_HOUSING.get(), ModelTemplates.FLAT_ITEM);

        // Discos: icono con LED teñido segun el estado de la celda y modelo de celda dentro del ME Drive.
        ModelTemplate discItem = new ModelTemplate(Optional.of(Identifier.withDefaultNamespace("item/generated")),
                Optional.empty(), TextureSlot.LAYER0, TextureSlot.LAYER1);
        Material led = new Material(Identifier.fromNamespaceAndPath("ae2", "item/storage_cell_led"));
        for (int i = 0; i < CELL_SIZES.length; i++) {
            String size = CELL_SIZES[i];
            Item disk = AETItems.DISK_DRIVES.get(i).get();

            Identifier model = discItem.create(disk,
                    TextureMapping.layer0(new Material(AE2Things.id("item/disk_drive_" + size)))
                            .put(TextureSlot.LAYER1, led),
                    itemModels.modelOutput);
            itemModels.itemModelOutput.accept(disk, ItemModelUtils.tintedModel(model,
                    ItemModelUtils.constantTint(-1), new DiskCellStateTintSource()));

            // Modelo de celda que AE2 pinta en el ME Drive (parent por tamaño y atlas compartido).
            Material atlas = new Material(AE2Things.id("block/drive/drive_cells"));
            ModelTemplate cell = new ModelTemplate(
                    Optional.of(Identifier.fromNamespaceAndPath("ae2", "block/drive_" + size + "_item_cell")),
                    Optional.empty(), TextureSlot.PARTICLE, CELL);
            cell.create(AE2Things.id("block/drive/cells/disk_" + size),
                    new TextureMapping().put(TextureSlot.PARTICLE, atlas).put(CELL, atlas),
                    blockModels.modelOutput);
        }
    }

    private static void workingBlock(BlockModelGenerators blockModels, Block block, String name,
            BooleanProperty working) {
        Identifier off = cubeColumn(blockModels, name, "side_off", name);
        Identifier on = cubeColumn(blockModels, name, "side_on", name + "_on");
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
                .with(BlockModelGenerators.createBooleanModelDispatch(working, plainVariant(on), plainVariant(off))));
        // El item del bloque usa el modelo apagado.
        blockModels.registerSimpleItemModel(block, off);
    }

    private static Identifier cubeColumn(BlockModelGenerators blockModels, String name, String side, String model) {
        TextureMapping mapping = new TextureMapping()
                .put(TextureSlot.END, new Material(AE2Things.id("block/" + name + "/top")))
                .put(TextureSlot.SIDE, new Material(AE2Things.id("block/" + name + "/" + side)));
        return ModelTemplates.CUBE_COLUMN.create(AE2Things.id("block/" + model), mapping, blockModels.modelOutput);
    }
}
