package velrondevs.ae2things.datagen;

import velrondevs.ae2things.AE2Things;
import velrondevs.ae2things.datagen.providers.AETBlockTagsProvider;
import velrondevs.ae2things.datagen.providers.AETLangProviderEn;
import velrondevs.ae2things.datagen.providers.AETLangProviderRu;
import velrondevs.ae2things.datagen.providers.AETLootTableProvider;
import velrondevs.ae2things.datagen.providers.AETModelProvider;
import velrondevs.ae2things.datagen.providers.AETRecipeProvider;

import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

@EventBusSubscriber(modid = AE2Things.MOD_ID)
public class DataGenerators {

    /**
     * Registros de datapack (recetas, advancements de recetas y loot tables).
     * En 26.3 ya no hay providers con PackOutput: se registran como bootstraps.
     */
    @SubscribeEvent
    public static void gatherRegistryEntries(GatherDataRegistryEntriesEvent event) {
        event.recipe(AETRecipeProvider::new)
                .lootTable(new LootTableProvider.SubProviderEntry(AETLootTableProvider::new,
                        LootContextParamSets.BLOCK));
    }

    /** Assets: lang, blockstates, modelos y definiciones de item. */
    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event) {
        event.createProvider(AETLangProviderEn::new);
        event.createProvider(AETLangProviderRu::new);
        event.createProvider(AETModelProvider::new);
    }

    /** Datos del servidor: tags (las recetas y loot tables van por GatherDataRegistryEntriesEvent). */
    @SubscribeEvent
    public static void gatherServerData(GatherDataEvent.Server event) {
        event.createProvider((output, lookupProvider) -> new AETBlockTagsProvider(output, lookupProvider));
    }
}
