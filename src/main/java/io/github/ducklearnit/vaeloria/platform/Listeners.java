package io.github.ducklearnit.vaeloria.platform;

/** Mọi lớp có hàm gắn {@link SubscribeEvent}. Thêm lớp mới thì thêm tên vào đây, ListenersTest sẽ báo nếu quên. */
public final class Listeners {
    private static final String ROOT = "io.github.ducklearnit.vaeloria.";

    public static final String[] COMMON = {
            "Greeting",
            "city.Arena",
            "city.City",
            "city.CityCommand",
            "city.Guild",
            "city.Masterwork",
            "city.Relics",
            "combat.Bulwark",
            "combat.Damage",
            "combat.Hunt",
            "combat.PlayerCombat",
            "combat.Tracks",
            "combat.Zones",
            "command.RpgDebugCommand",
            "magic.Bench",
            "magic.Magic",
            "magic.Ops",
            "npc.Chatter",
            "npc.Critters",
            "npc.NpcManager",
            "rpg.PlayerRpg$Events",
            "rules.Border",
            "rules.Mounts",
            "rules.WorldRules",
            "story.Director",
            "story.Encounters",
            "story.Films",
            "story.Hazards",
            "story.Quests",
            "story.RoadEvents",
            "story.Sluice",
            "story.Travel",
            "story.Yard",
            "world.Variants"};

    /** Chỉ nạp ở máy khách. */
    public static final String[] CLIENT = {
            "client.Ambience",
            "client.Archery",
            "client.Brace",
            "client.ClientInput",
            "client.Fence",
            "client.Film",
            "client.FilmCamera",
            "client.FilmMist",
            "client.Footprints",
            "client.Guide",
            "client.Meter",
            "client.Pen",
            "client.QuestHud",
            "client.RouteCheck",
            "client.SkipWarning",
            "client.Stage",
            "client.Use",
            "client.fx.Draws",
            "client.fx.Effects",
            "client.fx.Irons",
            "client.fx.Motion",
            "client.fx.Stands",
            "client.fx.Swings",
            "client.fx.Wands"};

    private Listeners() {}

    public static void register(String[] names) {
        for (String name : names) {
            try {
                EventBus.register(Class.forName(ROOT + name));
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException("Thiếu lớp " + name, e);
            }
        }
    }
}
