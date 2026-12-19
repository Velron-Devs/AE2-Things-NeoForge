package velrondevs.ae2things.datagen.providers;

import java.util.concurrent.CompletableFuture;

import velrondevs.ae2things.AE2Things;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;

public class AETBlockTagsProvider extends BlockTagsProvider {

    public AETBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, AE2Things.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(AE2Things.ADVANCED_INSCRIBER.getKey())
                .add(AE2Things.CRYSTAL_GROWTH.getKey());
    }
}
