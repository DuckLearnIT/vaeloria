package io.github.ducklearnit.vaeloria.city;

import io.github.ducklearnit.vaeloria.platform.OldData;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

/** Những gì kinh đô ghi sổ cho từng người: két ở ngân hàng, điểm hội, danh vọng, việc đang nhận. */
public final class CityData extends SavedData {
    private static final String NAME = "vaeloria_city";
    public static final int VAULT = 54;
    private final Map<UUID, Person> people = new HashMap<>();

    public final class Person {
        public final SimpleContainer vault = new SimpleContainer(VAULT);
        /** Các con số có tên: tien (đồng gửi), danh (danh vọng), diem:hội, xu:nước, dau:hạng. */
        private final Map<String, Integer> numbers = new LinkedHashMap<>();
        /** Việc hội đang nhận: mã việc và số đã làm. */
        public final Map<String, Integer> jobs = new LinkedHashMap<>();

        private Person() {
            vault.addListener(changed -> setDirty());
        }

        public int get(String key) {
            return numbers.getOrDefault(key, 0);
        }

        public void set(String key, int value) {
            numbers.put(key, value);
            setDirty();
        }

        public int add(String key, int amount) {
            set(key, get(key) + amount);
            return get(key);
        }

        public void touch() {
            setDirty();
        }

        /** Xóa các số đếm theo ngày đã cũ, dạng "ngay:số ngày:tên". */
        void forget(long day) {
            numbers.keySet().removeIf(key -> key.startsWith("ngay:") && Long.parseLong(key.split(":")[1]) < day);
        }
    }

    public static Person of(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        CityData data = level.getServer().overworld().getDataStorage().computeIfAbsent(new Factory<>(CityData::new, CityData::load, null), NAME);
        return data.people.computeIfAbsent(player.getUUID(), id -> data.new Person());
    }

    /** Ngày trong thế giới, đổi lúc 6 giờ sáng. */
    public static long day(ServerPlayer player) {
        return player.server.overworld().getDayTime() / 24000;
    }

    /** Số đếm chỉ tính trong hôm nay. */
    public static String today(ServerPlayer player, String key) {
        return "ngay:" + day(player) + ":" + key;
    }

    private static CityData load(CompoundTag tag, HolderLookup.Provider registries) {
        CityData data = new CityData();
        CompoundTag all = tag.getCompound("people");
        for (String id : all.getAllKeys()) {
            CompoundTag own = all.getCompound(id);
            Person person = data.new Person();
            ListTag items = own.getList("vault", Tag.TAG_COMPOUND);
            for (int i = 0; i < items.size(); i++) {
                CompoundTag item = items.getCompound(i);
                int slot = item.getByte("Slot") & 255;
                if (slot < VAULT) {
                    person.vault.setItem(slot, ItemStack.parseOptional(registries, OldData.item(item)));
                }
            }
            CompoundTag numbers = own.getCompound("numbers"), jobs = own.getCompound("jobs");
            numbers.getAllKeys().forEach(key -> person.numbers.put(key, numbers.getInt(key)));
            jobs.getAllKeys().forEach(key -> person.jobs.put(key, jobs.getInt(key)));
            data.people.put(UUID.fromString(id), person);
        }
        data.setDirty(false);
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("version", 1);
        CompoundTag all = new CompoundTag();
        people.forEach((id, person) -> {
            CompoundTag own = new CompoundTag(), numbers = new CompoundTag(), jobs = new CompoundTag();
            ListTag items = new ListTag();
            for (int i = 0; i < VAULT; i++) {
                if (!person.vault.getItem(i).isEmpty()) {
                    CompoundTag item = new CompoundTag();
                    item.putByte("Slot", (byte) i);
                    items.add(person.vault.getItem(i).save(registries, item));
                }
            }
            person.numbers.forEach(numbers::putInt);
            person.jobs.forEach(jobs::putInt);
            own.put("vault", items);
            own.put("numbers", numbers);
            own.put("jobs", jobs);
            all.put(id.toString(), own);
        });
        tag.put("people", all);
        return tag;
    }
}
