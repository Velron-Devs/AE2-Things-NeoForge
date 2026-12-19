package velrondevs.ae2things.datagen;

import java.util.List;
import java.util.Set;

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

@EventBusSubscriber(modid = AE2Things.MOD_ID)
public class DataGenerators {

    /** Assets: lang, blockstates, modelos y definiciones de item. */
    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event) {
        event.createProvider(AETLangProviderEn::new);
        event.createProvider(AETLangProviderRu::new);
        event.createProvider(AETModelProvider::new);
    }

    /** Datos del servidor: recetas, loot tables y tags. */
    @SubscribeEvent
    public static void gatherServerData(GatherDataEvent.Server event) {
        event.createProvider(AETRecipeProvider.Runner::new);
        event.createProvider((output, lookupProvider) -> new LootTableProvider(output, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(AETLootTableProvider::new, LootContextParamSets.BLOCK)),
                lookupProvider));
        event.createProvider((output, lookupProvider) -> new AETBlockTagsProvider(output, lookupProvider));
    }
}
