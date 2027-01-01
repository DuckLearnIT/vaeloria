package io.github.ducklearnit.vaeloria.magic;

import io.github.ducklearnit.vaeloria.combat.PlayerCombat;
import io.github.ducklearnit.vaeloria.core.Strokes;
import io.github.ducklearnit.vaeloria.item.StaffItem;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Quests;
import io.github.ducklearnit.vaeloria.story.Trade;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Việc làm lúc nghỉ: chọn biến thể, đặt nét tắt, khắc phép vào trượng, ráp và sửa trượng. */
public final class Spellcraft {
    public static final String[] VARIANTS = {"Nguyên bản", "Rộng", "Dồn", "Nhẹ"};
    public static final String[] VARIANT_ABOUT = {"Như lúc mới học.", "Rộng hơn một phần năm, yếu hơn một chút.", "Hẹp lại một phần năm, mạnh hơn một chút.", "Tốn ít mana hơn một phần tư, yếu hơn một chút."};
    static final float[] VARIANT_FORCE = {1, 0.88f, 1.1f, 0.9f};
    static final float[] VARIANT_SIZE = {1, 1.2f, 0.8f, 1};
    static final float[] VARIANT_COST = {1, 1, 1, 0.75f};
    private static final int SIGN_DOTS = 32;

    private Spellcraft() {}

    public static void pick(ServerPlayer player, String spell, int variant) {
        RpgData data = PlayerRpg.get(player);
        if (Spell.ALL.containsKey(spell) && Magic.rank(data, spell) >= 3 && variant >= 0 && variant < VARIANTS.length) {
            data.variants.put(spell, variant);
            PlayerRpg.changed(player);
        }
    }

    /** Đặt nét tắt. Nét phải khác hẳn nét của các hệ và các nét tắt đã có. */
    static void sign(ServerPlayer player, String spell, double[] dots) {
        RpgData data = PlayerRpg.get(player);
        if (!Spell.ALL.containsKey(spell) || Magic.rank(data, spell) < 4 || dots.length < 8) {
            return;
        }
        Strokes.Result plain = Strokes.read(dots, g -> g.element);
        if (plain == null) {
            return;
        }
        if (plain.score() > 0.5f) {
            tell(player, "Nét này giống nét " + plain.glyph().title + " quá, hãy vẽ kiểu khác.");
            return;
        }
        for (Map.Entry<String, int[]> other : data.shortcuts.entrySet()) {
            if (!other.getKey().equals(spell) && Strokes.likeness(dots, Strokes.unpack(other.getValue())) > 0.5f) {
                tell(player, "Nét này giống nét tắt của " + Spell.ALL.get(other.getKey()).name() + ", hãy vẽ kiểu khác.");
                return;
            }
        }
        data.shortcuts.put(spell, Strokes.pack(dots, SIGN_DOTS));
        PlayerCombat.sound(player, SoundEvents.AMETHYST_BLOCK_RESONATE, 1, 1.2f);
        PlayerRpg.changed(player);
    }

    public static void forget(ServerPlayer player, String spell) {
        if (PlayerRpg.get(player).shortcuts.remove(spell) != null) {
            PlayerRpg.changed(player);
        }
    }

    public static void engrave(ServerPlayer player, String spell) {
        ItemStack staff = player.getMainHandItem();
        if (staff.getItem() instanceof StaffItem && Spell.ALL.containsKey(spell) && Magic.rank(PlayerRpg.get(player), spell) >= 2 && !PlayerCombat.fighting(player)) {
            StaffItem.engrave(staff, spell);
            PlayerCombat.sound(player, SoundEvents.UI_STONECUTTER_TAKE_RESULT, 1, 0.9f);
        }
    }

    /** Quấn tạm bằng sợi sậy, làm được ở bất cứ đâu khi không đánh nhau. */
    public static void wrap(ServerPlayer player) {
        ItemStack staff = player.getMainHandItem();
        if (staff.getItem() instanceof StaffItem && StaffItem.worn(staff) > 0 && Trade.has(player, WRAP) && !PlayerCombat.fighting(player)) {
            WRAP.forEach(entry -> Quests.takeItem(player, entry));
            StaffItem.mend(staff, 0.3f);
            PlayerCombat.sound(player, SoundEvents.WOOL_PLACE, 1, 0.8f);
        }
    }

    public static final List<String> WRAP = List.of("vaeloria:reed_fiber*2");

    /** Nguyên liệu để thay một phần của trượng. */
    public static List<String> cost(String slot, int index) {
        return switch (slot) {
            case "shaft" -> List.of(List.<String>of(), List.of("vaeloria:reed_fiber*3"), List.of("vaeloria:moss_bone*3", "vaeloria:boar_tusk*2")).get(index);
            case "core" -> List.of(List.<String>of(), List.of("vaeloria:maple_resin*4"), List.of("vaeloria:mist_sac*3"), List.of("vaeloria:iron_feather*3"), List.of("vaeloria:stone_back*2"), List.of("vaeloria:thorn_antler*1")).get(index);
            default -> List.of("vaeloria:solbrook_iron*2");
        };
    }

    public static int price(String slot, int index) {
        return switch (slot) {
            case "shaft" -> new int[] {40, 80, 120}[index];
            case "core" -> index == 0 ? 0 : 120;
            default -> 90;
        };
    }

    public static int mendPrice(ItemStack staff) {
        return StaffItem.worn(staff) == 0 ? 0 : Math.max(5, Math.round((1 - StaffItem.left(staff)) * 50 * ((StaffItem) staff.getItem()).gearTier()));
    }

    /** Thay một phần ở bàn ráp trượng. */
    public static void fit(ServerPlayer player, String slot, int index) {
        ItemStack staff = player.getMainHandItem();
        int count = switch (slot) {
            case "shaft" -> StaffItem.Shaft.values().length;
            case "core" -> StaffItem.Core.values().length;
            case "head" -> StaffItem.Head.values().length;
            default -> 0;
        };
        if (!(staff.getItem() instanceof StaffItem) || index < 0 || index >= count || StaffItem.part(staff, slot, count) == index) {
            return;
        }
        RpgData data = PlayerRpg.get(player);
        if (data.copper < price(slot, index) || !Trade.has(player, cost(slot, index))) {
            return;
        }
        data.copper -= price(slot, index);
        cost(slot, index).forEach(entry -> Quests.takeItem(player, entry));
        StaffItem.fit(staff, slot, index);
        PlayerCombat.sound(player, SoundEvents.SMITHING_TABLE_USE, 0.8f, 1);
        PlayerRpg.changed(player);
        Quests.event(player, "staff", slot);
    }

    public static void mend(ServerPlayer player) {
        ItemStack staff = player.getMainHandItem();
        RpgData data = PlayerRpg.get(player);
        if (staff.getItem() instanceof StaffItem && StaffItem.worn(staff) > 0 && data.copper >= mendPrice(staff)) {
            data.copper -= mendPrice(staff);
            StaffItem.mend(staff, 1);
            PlayerCombat.sound(player, SoundEvents.ANVIL_USE, 0.7f, 1.1f);
            PlayerRpg.changed(player);
        }
    }

    private static void tell(Player player, String text) {
        player.displayClientMessage(Component.literal(text), true);
        VaeloriaNetwork.toast((ServerPlayer) player, Component.literal("Chưa đặt được nét"), Component.literal(text));
    }
}
