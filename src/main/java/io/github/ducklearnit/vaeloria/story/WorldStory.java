package io.github.ducklearnit.vaeloria.story;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Sự thật của thế giới: boss đã hạ, cổng đã mở, đám quái nào vừa bị dọn. */
public final class WorldStory extends SavedData {
    private static final String NAME = "vaeloria_story";
    private final Set<String> flags = new LinkedHashSet<>();
    /** Tên và thời điểm (game time) một việc sẽ quay lại như cũ. */
    private final Map<String, Long> timers = new LinkedHashMap<>();

    /** Đoạn diễn đang chạy và số tick đã qua, lưu lại để thoát ra vào lại vẫn diễn tiếp. */
    final Map<String, Integer> plays = new LinkedHashMap<>();
    /** Có cờ vừa đổi mà máy khách chưa biết. */
    boolean unsent;

    public static WorldStory get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(new Factory<>(WorldStory::new, WorldStory::load, null), NAME);
    }

    private static WorldStory load(CompoundTag tag, HolderLookup.Provider registries) {
        WorldStory story = new WorldStory();
        tag.getList("flags", Tag.TAG_STRING).forEach(flag -> story.flags.add(flag.getAsString()));
        CompoundTag timers = tag.getCompound("timers");
        timers.getAllKeys().forEach(key -> story.timers.put(key, timers.getLong(key)));
        CompoundTag plays = tag.getCompound("plays");
        plays.getAllKeys().forEach(key -> story.plays.put(key, plays.getInt(key)));
        return story;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("version", 1);
        ListTag list = new ListTag();
        flags.forEach(flag -> list.add(StringTag.valueOf(flag)));
        tag.put("flags", list);
        CompoundTag saved = new CompoundTag();
        timers.forEach(saved::putLong);
        tag.put("timers", saved);
        CompoundTag running = new CompoundTag();
        plays.forEach(running::putInt);
        tag.put("plays", running);
        return tag;
    }

    public boolean has(String flag) {
        return flags.contains(flag);
    }

    public Set<String> flags() {
        return flags;
    }

    public void set(String flag, boolean on) {
        if (on ? flags.add(flag) : flags.remove(flag)) {
            unsent = true;
            setDirty();
        }
    }

    public boolean waiting(String name, long now) {
        Long until = timers.get(name);
        if (until != null && until <= now) {
            timers.remove(name);
            setDirty();
            return false;
        }
        return until != null;
    }

    public void wait(String name, long until) {
        timers.put(name, until);
        setDirty();
    }
}
