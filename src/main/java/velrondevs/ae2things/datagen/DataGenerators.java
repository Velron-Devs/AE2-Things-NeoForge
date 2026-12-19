package velrondevs.ae2things.datagen;

import java.util.List;
import java.util.Set;

import velrondevs.ae2things.AE2Things;
import velrondevs.ae2things.datagen.providers.AETBlockStateProvider;
import velrondevs.ae2things.datagen.providers.AETBlockTagsProvider;
import velrondevs.ae2things.datagen.providers.AETItemModelProvider;
import velrondevs.ae2things.datagen.providers.AETLangProviderEn;
import velrondevs.ae2things.datagen.providers.AETLangProviderRu;
import velrondevs.ae2things.datagen.providers.AETLootTableProvider;
import velrondevs.ae2things.datagen.providers.AETRecipeProvider;

import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = AE2Things.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        var lookupProvider = event.getLookupProvider();

        // Lang
        generator.addProvider(event.includeClient(), new AETLangProviderEn(output));
        generator.addProvider(event.includeClient(), new AETLangProviderRu(output));

        // Blockstates y modelos
        generator.addProvider(event.includeClient(), new AETBlockStateProvider(output, existingFileHelper));
        generator.addProvider(event.includeClient(), new AETItemModelProvider(output, existingFileHelper));

        // Datos del servidor
        generator.addProvider(event.includeServer(), new AETRecipeProvider(output, lookupProvider));
        generator.addProvider(event.includeServer(), new LootTableProvider(output, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(AETLootTableProvider::new, LootContextParamSets.BLOCK)),
                lookupProvider));
        generator.addProvider(event.includeServer(),
                new AETBlockTagsProvider(output, lookupProvider, existingFileHelper));
    }
}
