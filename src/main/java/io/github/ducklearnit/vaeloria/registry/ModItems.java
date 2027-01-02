package io.github.ducklearnit.vaeloria.registry;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.item.HealingFood;
import io.github.ducklearnit.vaeloria.item.LoreItem;
import io.github.ducklearnit.vaeloria.item.RpgArmor;
import io.github.ducklearnit.vaeloria.item.RpgBow;
import io.github.ducklearnit.vaeloria.item.RpgShield;
import io.github.ducklearnit.vaeloria.item.RpgWeapon;
import io.github.ducklearnit.vaeloria.item.StaffItem;
import io.github.ducklearnit.vaeloria.platform.DeferredRegister;
import io.github.ducklearnit.vaeloria.platform.RegistryObject;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

public final class ModItems {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, Vaeloria.MOD_ID);
    /** Món của các hồi sau, chưa cho hiện. */
    private static final java.util.Set<String> WAITING = java.util.Set.of("lyra_map", "mill_gear", "royal_writ", "well_record", "locket", "sluice_handle", "toy_horse",
            "deserter_cleaver", "stone_shard", "rorik_ring", "broodmother_eye", "servitor_core", "memory_shard", "yard_drawblade", "yard_twins", "yard_greatsword", "oathbreaker", "yard_knives", "yard_crossbow", "yard_trapper");
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(BuiltInRegistries.CREATIVE_MODE_TAB, Vaeloria.MOD_ID);

    public static final RegistryObject<Item> APPRENTICE_SWORD = item("apprentice_sword", () -> new RpgWeapon("truong_kiem", 1, 0, 1.7f));
    public static final RegistryObject<Item> HORSE_WHISTLE = item("horse_whistle", () -> new LoreItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    static {
        item("solbrook_blade", () -> new RpgWeapon("truong_kiem", 1, 4, 1.7f));
        item("deserter_cleaver", () -> new RpgWeapon("truong_kiem", 1, 5, 1.3f));
        item("oathbreaker", () -> new RpgWeapon("dai_kiem", 2, 0, 0.9f));
        item("whitestone_sword", () -> new RpgWeapon("truong_kiem", 2, 0, 1.7f));
        item("hunter_knife", () -> new RpgWeapon("lieu_kiem", 2, 0, 2.5f));
        item("willow_rapier", () -> new RpgWeapon("lieu_kiem", 1, 3, 2.3f));
        item("whitestone_rapier", () -> new RpgWeapon("lieu_kiem", 2, 0, 2.3f));
        item("yard_drawblade", () -> new RpgWeapon("kiem_rut_vo", 1, 4, 1.5f));
        item("yard_twins", () -> new RpgWeapon("song_kiem", 1, 4, 2.9f));
        item("yard_greatsword", () -> new RpgWeapon("dai_kiem", 1, 4, 0.85f));
        item("ash_longbow", () -> new RpgWeapon("truong_cung", 1, 0, 1.6f));
        item("solbrook_longbow", () -> new RpgWeapon("truong_cung", 1, 4, 1.6f));
        item("whitestone_longbow", () -> new RpgWeapon("truong_cung", 2, 0, 1.6f));
        item("hunter_shortbow", () -> new RpgWeapon("doan_cung", 1, 3, 1.6f));
        item("whitestone_shortbow", () -> new RpgWeapon("doan_cung", 2, 0, 1.6f));
        item("yard_knives", () -> new RpgWeapon("phi_dao", 1, 4, 1.6f));
        item("yard_crossbow", () -> new RpgWeapon("no", 1, 4, 1.6f));
        item("yard_trapper", () -> new RpgWeapon("tho_bay", 1, 4, 1.6f));
        for (io.github.ducklearnit.vaeloria.core.Tip tip : io.github.ducklearnit.vaeloria.core.Tip.values()) {
            if (!tip.item.isEmpty()) {
                item(tip.item, () -> new LoreItem(new Item.Properties()));
            }
        }
        item("bowstring", () -> new io.github.ducklearnit.vaeloria.item.WhetstoneItem(new Item.Properties().stacksTo(16), io.github.ducklearnit.vaeloria.item.WhetstoneItem.Use.STRING));
        item("rough_bulwark", () -> new RpgWeapon("khien_bua", 1, 0, 1.4f));
        item("solbrook_bulwark", () -> new RpgWeapon("khien_bua", 1, 4, 1.4f));
        item("whitestone_bulwark", () -> new RpgWeapon("khien_bua", 2, 0, 1.4f));
        item("willow_tower", () -> new RpgWeapon("khien_giao", 1, 3, 1.5f));
        item("whitestone_tower", () -> new RpgWeapon("khien_giao", 2, 0, 1.5f));
        item("yard_gauntlets", () -> new RpgWeapon("gang_sat", 1, 4, 2.5f));
        item("yard_flail", () -> new RpgWeapon("xich_chuy", 1, 4, 1.3f));
        item("yard_waraxe", () -> new RpgWeapon("riu_chien", 1, 4, 1.3f));
        item("dent_hammer", () -> new io.github.ducklearnit.vaeloria.item.WhetstoneItem(new Item.Properties().stacksTo(16), io.github.ducklearnit.vaeloria.item.WhetstoneItem.Use.HAMMER));
        item("apprentice_staff", () -> new StaffItem(1, 0));
        item("solbrook_staff", () -> new StaffItem(1, 4));
        item("whitestone_staff", () -> new StaffItem(2, 0));
        if (CombatData.TESTING) { // món đồ để thử các nhánh chưa chốt, không có trong bản phát hành
            CombatData.STYLES.forEach((id, style) -> item("test_" + id, () -> style.kind().equals("bow") ? new RpgBow(id, 1, 0) : new RpgWeapon(id, 1, 0, 1.6f)));
            item("test_shield", () -> new RpgShield(1, 0));
        }
        item("apprentice_garb", () -> new RpgArmor(1, 0, "apprentice_garb"));
        item("solbrook_mail", () -> new RpgArmor(1, 4, "solbrook_mail"));
        item("whitestone_plate", () -> new RpgArmor(2, 0, "whitestone_plate"));
        for (String id : new String[] {"solbrook_iron", "moss_bone", "deserter_badge", "boar_tusk", "maple_resin", "reed_fiber", "grey_cloth", "stone_shard", "crawler_shell", "whitestone_ingot"}) {
            item(id, () -> new LoreItem(new Item.Properties()));
        }
        for (String id : new String[] {"thorn_antler", "rorik_ring", "broodmother_eye", "servitor_core", "vaelen_insignia", "guardian_core", "memory_shard", "stone_back", "mist_sac", "iron_feather"}) {
            item(id, () -> new LoreItem(new Item.Properties().rarity(Rarity.RARE)));
        }
        for (String id : new String[] {"festival_lantern", "well_key", "cassian_letter", "lyra_map", "mill_gear", "royal_writ", "well_record", "locket", "sluice_handle", "toy_horse", "garrick_hammer", "iron_axle", "garrick_bar", "dam_key", "elena_file", "pass_treaty", "vault_sigil", "elena_book"}) {
            item(id, () -> new LoreItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
        }
        item("whetstone", () -> new io.github.ducklearnit.vaeloria.item.WhetstoneItem(new Item.Properties().stacksTo(16)));
        item("seal_aurelia", () -> new LoreItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
        item("tilda_bread", () -> new HealingFood(25, 24, false));
        item("apple_tart", () -> new HealingFood(35, 28, false));
        item("hunter_stew", () -> new HealingFood(50, 32, false));
        item("willow_tonic", () -> new HealingFood(45, 16, true));
        item("elena_tonic", () -> new HealingFood(75, 16, true));
        TABS.register("main", () -> FabricItemGroup.builder().title(Component.translatable("itemGroup.vaeloria"))
                .icon(() -> new ItemStack(APPRENTICE_SWORD.get()))
                .displayItems((parameters, output) -> ITEMS.getEntries().stream().filter(entry -> !WAITING.contains(entry.getId().getPath()))
                        .forEach(entry -> output.accept(entry.get()))).build());
    }

    private ModItems() {}

    private static RegistryObject<Item> item(String id, Supplier<Item> supplier) {
        return ITEMS.register(id, supplier);
    }

    public static void register() {
        ITEMS.register();
    }

    /** Gọi sau khi mọi món đồ đã vào game, vì thẻ đồ cần tới chúng. */
    public static void registerTabs() {
        TABS.register();
    }
}
