package io.github.ducklearnit.vaeloria.rpg;

import io.github.ducklearnit.vaeloria.core.Balance;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/** Toàn bộ tiến trình của một người chơi. Server giữ bản thật, máy khách nhận bản sao để vẽ. */
public final class RpgData {
    /** Tăng khi đổi cấu trúc, rồi chuyển bản cũ trong {@link #load}. */
    private static final int SAVE_VERSION = 1;
    public static final int QUEST_DONE = 1000;

    public int level = 1;
    public int xp;
    public int copper;
    public int van;
    /** Nghề chính và nghề phụ (học giao lưu), rỗng là chưa có. */
    public String job = "";
    public String side = "";
    /** Độ thuần thục theo mã nhánh vũ khí. */
    public final Map<String, Integer> mastery = new LinkedHashMap<>();
    /** Chiêu kiếm đã học: số lần dùng trúng. */
    public final Map<String, Integer> arts = new LinkedHashMap<>();
    /** Chiêu của địch đã đỡ đúng: số lần, dạng "deserter:chem". */
    public final Map<String, Integer> studies = new LinkedHashMap<>();
    /** Kiếm lộ tự đặt theo loại kiếm, dạng "tên|chuỗi nhát|chiêu gốc". */
    public final Map<String, String> forms = new LinkedHashMap<>();
    /** Biến thể đã chọn cho phép ở bậc Tinh. */
    public final Map<String, Integer> variants = new LinkedHashMap<>();
    /** Nét tắt tự đặt cho phép đã nhập thần: các điểm x, y nhân một trăm. */
    public final Map<String, int[]> shortcuts = new LinkedHashMap<>();
    /** Chiêu đặt ở phím chiêu riêng; rỗng thì dùng chiêu đầu của món đang cầm. */
    public String skill = "";
    /** Nhiệm vụ đã nhận: số bước đang làm, hoặc {@link #QUEST_DONE}. */
    public final Map<String, Integer> quests = new LinkedHashMap<>();
    /** Số đếm của bước đang làm, theo mã nhiệm vụ. */
    public final Map<String, Integer> counts = new LinkedHashMap<>();
    public final Set<String> flags = new LinkedHashSet<>();
    public final Set<String> places = new LinkedHashSet<>();
    public String tracked = "";
    public String shrine = "";

    public boolean done(String quest) {
        return quests.getOrDefault(quest, -1) == QUEST_DONE;
    }

    public boolean active(String quest) {
        int stage = quests.getOrDefault(quest, -1);
        return stage >= 0 && stage < QUEST_DONE;
    }

    /** @return số cấp vừa tăng */
    public int addXp(int amount) {
        int before = level;
        xp += amount;
        while (level < Balance.MAX_LEVEL && xp >= Balance.xpToNext(level)) {
            xp -= Balance.xpToNext(level);
            level++;
        }
        return level - before;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("version", SAVE_VERSION);
        tag.putInt("level", level);
        tag.putInt("xp", xp);
        tag.putInt("copper", copper);
        tag.putInt("van", van);
        tag.putString("job", job);
        tag.putString("side", side);
        tag.putString("skill", skill);
        tag.put("mastery", ints(mastery));
        tag.put("variants", ints(variants));
        tag.put("arts", ints(arts));
        tag.put("studies", ints(studies));
        CompoundTag own = new CompoundTag();
        forms.forEach(own::putString);
        tag.put("forms", own);
        CompoundTag signs = new CompoundTag();
        shortcuts.forEach(signs::putIntArray);
        tag.put("shortcuts", signs);
        tag.put("quests", ints(quests));
        tag.put("counts", ints(counts));
        tag.put("flags", strings(flags));
        tag.put("places", strings(places));
        tag.putString("tracked", tracked);
        tag.putString("shrine", shrine);
        return tag;
    }

    public void load(CompoundTag tag) {
        level = Math.max(1, tag.getInt("level"));
        xp = tag.getInt("xp");
        copper = tag.getInt("copper");
        van = tag.getInt("van");
        job = tag.getString("job");
        side = tag.getString("side");
        skill = tag.getString("skill");
        read(tag.getCompound("mastery"), mastery);
        read(tag.getCompound("variants"), variants);
        read(tag.getCompound("arts"), arts);
        read(tag.getCompound("studies"), studies);
        forms.clear();
        CompoundTag own = tag.getCompound("forms");
        own.getAllKeys().forEach(key -> forms.put(key, own.getString(key)));
        shortcuts.clear();
        CompoundTag signs = tag.getCompound("shortcuts");
        signs.getAllKeys().forEach(key -> shortcuts.put(key, signs.getIntArray(key)));
        read(tag.getCompound("quests"), quests);
        read(tag.getCompound("counts"), counts);
        read(tag.getList("flags", Tag.TAG_STRING), flags);
        read(tag.getList("places", Tag.TAG_STRING), places);
        tracked = tag.getString("tracked");
        shrine = tag.getString("shrine");
    }

    private static CompoundTag ints(Map<String, Integer> map) {
        CompoundTag tag = new CompoundTag();
        map.forEach(tag::putInt);
        return tag;
    }

    private static ListTag strings(Set<String> set) {
        ListTag list = new ListTag();
        set.forEach(value -> list.add(StringTag.valueOf(value)));
        return list;
    }

    private static void read(CompoundTag tag, Map<String, Integer> map) {
        map.clear();
        tag.getAllKeys().forEach(key -> map.put(key, tag.getInt(key)));
    }

    private static void read(ListTag list, Set<String> set) {
        set.clear();
        list.forEach(value -> set.add(value.getAsString()));
    }
}
