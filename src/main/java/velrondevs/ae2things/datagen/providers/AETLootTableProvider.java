package velrondevs.ae2things.datagen.providers;

import java.util.Set;

import velrondevs.ae2things.AE2Things;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

public class AETLootTableProvider extends BlockLootSubProvider {

    public AETLootTableProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropSelf(AE2Things.ADVANCED_INSCRIBER.get());
        dropSelf(AE2Things.CRYSTAL_GROWTH.get());
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return AE2Things.BLOCKS.getEntries().stream().map(h -> (Block) h.get())::iterator;
    }
}
