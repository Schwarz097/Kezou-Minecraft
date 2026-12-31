package com.schwarz097.kezoumod.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class DivinationRequests extends SavedData {
    public static final int MAX_INCOMING = 32;
    public static final int MAX_OUTGOING = 8;

    public record Request(UUID id, UUID requester, UUID caster,
                          String requesterName, String question) {}
    private record Lock(int lower, long until) {}

    private final Map<UUID, Request> requests = new LinkedHashMap<>();
    private final Map<UUID, Lock> locks = new LinkedHashMap<>();

    public static DivinationRequests get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(DivinationRequests::new, DivinationRequests::load),
                "kezoumod_divination_requests");
    }

    private static DivinationRequests load(CompoundTag tag, HolderLookup.Provider registries) {
        DivinationRequests data = new DivinationRequests();
        ListTag list = tag.getList("Requests", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (!entry.hasUUID("Id") || !entry.hasUUID("Requester") || !entry.hasUUID("Caster")) continue;
            Request request = new Request(entry.getUUID("Id"), entry.getUUID("Requester"),
                    entry.getUUID("Caster"), entry.getString("Name"), entry.getString("Question"));
            data.requests.put(request.id(), request);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Request request : requests.values()) {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Id", request.id());
            entry.putUUID("Requester", request.requester());
            entry.putUUID("Caster", request.caster());
            entry.putString("Name", request.requesterName());
            entry.putString("Question", request.question());
            list.add(entry);
        }
        tag.put("Requests", list);
        return tag;
    }

    public List<Request> incoming(UUID caster) {
        return requests.values().stream().filter(r -> r.caster().equals(caster)).toList();
    }

    public List<Request> needleOrder(UUID caster, long time) {
        return incoming(caster).stream().sorted((a, b) -> Long.compare(
                lockUntil(b.id(), time), lockUntil(a.id(), time))).toList();
    }

    private long lockUntil(UUID id, long time) {
        Lock lock = locks.get(id);
        return lock == null || lock.until() < time ? 0L : lock.until();
    }

    public boolean canSubmit(UUID requester, UUID caster) {
        return incoming(caster).size() < MAX_INCOMING
                && requests.values().stream().filter(r -> r.requester().equals(requester)).count() < MAX_OUTGOING;
    }

    public Request add(UUID requester, UUID caster, String name, String question) {
        Request request = new Request(UUID.randomUUID(), requester, caster, name, question);
        requests.put(request.id(), request);
        setDirty();
        return request;
    }

    public Request find(UUID id, UUID caster) {
        Request request = requests.get(id);
        return request != null && request.caster().equals(caster) ? request : null;
    }

    public void lock(UUID id, int lower, long time) {
        locks.put(id, new Lock(lower, time + 2400));
    }

    public int lockedLower(UUID id, long time) {
        Lock lock = locks.get(id);
        return lock == null || lock.until() < time ? 0 : lock.lower();
    }

    public void remove(UUID id) {
        requests.remove(id);
        locks.remove(id);
        setDirty();
    }
}
