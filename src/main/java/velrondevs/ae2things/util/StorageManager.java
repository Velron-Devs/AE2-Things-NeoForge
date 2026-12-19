package velrondevs.ae2things.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import org.jetbrains.annotations.Nullable;

import velrondevs.ae2things.AE2Things;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public class StorageManager extends SavedData {

    private record DiskEntry(UUID uuid, DataStorage data) {
        static final Codec<DiskEntry> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                UUIDUtil.CODEC.fieldOf(Constants.DISKUUID).forGetter(DiskEntry::uuid),
                DataStorage.CODEC.fieldOf(Constants.DISKDATA).forGetter(DiskEntry::data))
                .apply(builder, DiskEntry::new));
    }

    private static final Codec<StorageManager> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            DiskEntry.CODEC.listOf().optionalFieldOf(Constants.DISKLIST, List.of())
                    .forGetter(StorageManager::entries))
            .apply(builder, StorageManager::new));

    private static final SavedDataType<StorageManager> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(AE2Things.MOD_ID, Constants.MANAGER_NAME),
            () -> new StorageManager(),
            CODEC,
            null);

    private final Map<UUID, DataStorage> disks;

    /**
     * Registries used to (de)serialize AE keys. Null for the default instance created before the server starts.
     */
    @Nullable
    private HolderLookup.Provider registries;

    public StorageManager() {
        disks = new HashMap<>();
        this.setDirty();
    }

    private StorageManager(List<DiskEntry> entries) {
        this.disks = new HashMap<>();
        for (var entry : entries) {
            this.disks.put(entry.uuid(), entry.data());
        }
    }

    private List<DiskEntry> entries() {
        var list = new ArrayList<DiskEntry>(disks.size());
        for (Map.Entry<UUID, DataStorage> entry : disks.entrySet()) {
            list.add(new DiskEntry(entry.getKey(), entry.getValue()));
        }
        return list;
    }

    /**
     * @return The registries needed to (de)serialize AE keys, or null if they are not available yet (e.g. default
     *         instance used before the server has started).
     */
    @Nullable
    public HolderLookup.Provider getRegistries() {
        if (registries != null) {
            return registries;
        }
        var server = ServerLifecycleHooks.getCurrentServer();
        return server != null ? server.registryAccess() : null;
    }

    public void updateDisk(UUID uuid, DataStorage dataStorage) {
        disks.put(uuid, dataStorage);
        setDirty();
    }

    public void removeDisk(UUID uuid) {
        disks.remove(uuid);
        setDirty();
    }

    public boolean hasUUID(UUID uuid) {
        return disks.containsKey(uuid);
    }

    public DataStorage getOrCreateDisk(UUID uuid) {
        if (!disks.containsKey(uuid)) {
            updateDisk(uuid, new DataStorage());
        }
        return disks.get(uuid);
    }

    public void modifyDisk(UUID diskID, ListTag stackKeys, long[] stackAmounts, long itemCount) {
        DataStorage diskToModify = getOrCreateDisk(diskID);
        if (stackKeys != null && stackAmounts != null) {
            diskToModify.stackKeys = stackKeys;
            diskToModify.stackAmounts = stackAmounts;
        }
        diskToModify.itemCount = itemCount;

        updateDisk(diskID, diskToModify);
    }

    public static StorageManager getInstance(MinecraftServer server) {
        ServerLevel world = server.getLevel(ServerLevel.OVERWORLD);
        StorageManager manager = world.getDataStorage().computeIfAbsent(TYPE);
        manager.registries = server.registryAccess();
        return manager;
    }
}
