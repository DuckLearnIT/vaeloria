package io.github.ducklearnit.vaeloria.magic;

import com.google.gson.reflect.TypeToken;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.core.Glyph;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Một phép vẽ, đọc từ spells.json (file này do tools/magic/spells.py sinh ra).
 *
 * @param no       số thứ tự trong sổ phép
 * @param elements một hệ, hoặc hai hệ với phép hòa hệ
 * @param shape    nét hình, id của {@link Glyph}
 * @param mana     mana tốn khi vẽ cỡ thường
 * @param cooldown hồi chiêu, tính bằng tick
 * @param wear     hao trượng
 * @param power    hệ số sát thương chính so với một đòn thường
 * @param run      các cách ra phép ở Ops, cách nhau bằng dấu cách
 * @param woes     trạng thái gây ra khi trúng, dạng "root:40 wet:160"
 * @param prop     tên hình khối trong mục props
 * @param args     các con số riêng của phép
 */
public record Spell(int no, String name, String about, List<String> elements, String shape, int mana, int cooldown, int wear, float power,
                    String run, String woes, String prop, String sound, float pitch, Map<String, Float> args) {
    /**
     * Hình khối tạm của phép, vẽ bằng thực thể chứ không đặt khối thật nên không bao giờ làm đổi thế giới.
     *
     * @param blocks các khối chồng từ dưới lên
     * @param solid  chặn được người, quái và đạn
     * @param spin   độ quay mỗi tick
     * @param glow   sáng trong bóng tối
     * @param taper  mỗi khối trên nhỏ lại chừng này lần, để ra hình chóp
     */
    public record Prop(List<String> blocks, float scale, boolean solid, float spin, boolean glow, float taper) {}

    private record Table(LinkedHashMap<String, Spell> spells, LinkedHashMap<String, Prop> props) {}

    private static final Table TABLE = NpcData.read("/data/vaeloria/combat/spells.json", new TypeToken<Table>() {});
    public static final Map<String, Spell> ALL = TABLE.spells;
    public static final Map<String, Prop> PROPS = TABLE.props;

    public Element element() {
        return Element.of(elements.get(0));
    }

    public Element other() {
        return elements.size() < 2 ? null : Element.of(elements.get(1));
    }

    public boolean fused() {
        return elements.size() > 1;
    }

    public Glyph glyph() {
        return Glyph.valueOf(shape.toUpperCase(java.util.Locale.ROOT));
    }

    public float arg(String key, float fallback) {
        return args == null ? fallback : args.getOrDefault(key, fallback);
    }

    /** @return mã phép, null nếu hai hệ đó chưa có phép với hình này */
    public static String find(List<Glyph> elements, Glyph shape) {
        for (Map.Entry<String, Spell> entry : ALL.entrySet()) {
            Spell spell = entry.getValue();
            if (spell.shape.equals(shape.id()) && spell.elements.size() == elements.size() && elements.stream().allMatch(e -> spell.elements.contains(e.id()))) {
                return entry.getKey();
            }
        }
        return null;
    }

    public static List<String> problems(Set<String> runs) {
        List<String> bad = new ArrayList<>();
        Set<String> seen = new java.util.HashSet<>();
        ALL.forEach((id, spell) -> {
            for (String run : spell.run.split(" ")) {
                if (!runs.contains(run)) {
                    bad.add(id + ": không có cách ra phép " + run);
                }
            }
            if (spell.prop != null && !PROPS.containsKey(spell.prop)) {
                bad.add(id + ": không có hình " + spell.prop);
            }
            if (!seen.add(new java.util.TreeSet<>(spell.elements) + spell.shape)) {
                bad.add(id + ": trùng nét với phép khác");
            }
            spell.element();
            spell.glyph();
        });
        return bad;
    }
}
