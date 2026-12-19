package velrondevs.ae2things.util;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import velrondevs.ae2things.storage.DISKCellInventory;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public class DataStorage {

    public static final DataStorage EMPTY = new DataStorage();

    /**
     * Persistent form of a DISK's contents: the serialized keys (one compound per key), the matching amounts and the
     * cached total item count.
     */
    public static final Codec<DataStorage> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            CompoundTag.CODEC.listOf().optionalFieldOf(DISKCellInventory.STACK_KEYS, List.of())
                    .forGetter(DataStorage::keysAsList),
            Codec.LONG.listOf().optionalFieldOf(DISKCellInventory.STACK_AMOUNTS, List.of())
                    .forGetter(DataStorage::amountsAsList),
            Codec.LONG.optionalFieldOf(DISKCellInventory.ITEM_COUNT_TAG, 0L)
                    .forGetter(data -> data.itemCount))
            .apply(builder, DataStorage::fromLists));

    public ListTag stackKeys;
    public long[] stackAmounts;
    public long itemCount;

    public DataStorage() {
        stackKeys = new ListTag();
        stackAmounts = new long[0];
        itemCount = 0;
    }

    public DataStorage(ListTag stackKeys, long[] stackAmounts, long itemCount) {
        this.stackKeys = stackKeys;
        this.stackAmounts = stackAmounts;
        this.itemCount = itemCount;
    }

    private List<CompoundTag> keysAsList() {
        var list = new ArrayList<CompoundTag>(stackKeys.size());
        for (int i = 0; i < stackKeys.size(); i++) {
            list.add(stackKeys.getCompoundOrEmpty(i));
        }
        return list;
    }

    private List<Long> amountsAsList() {
        var list = new ArrayList<Long>(stackAmounts.length);
        for (long amount : stackAmounts) {
            list.add(amount);
        }
        return list;
    }

    private static DataStorage fromLists(List<CompoundTag> keys, List<Long> amounts, long itemCount) {
        var stackKeys = new ListTag();
        stackKeys.addAll(keys);
        var stackAmounts = new long[amounts.size()];
        for (int i = 0; i < stackAmounts.length; i++) {
            stackAmounts[i] = amounts.get(i);
        }
        return new DataStorage(stackKeys, stackAmounts, itemCount);
    }
}
