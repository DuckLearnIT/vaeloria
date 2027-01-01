package io.github.ducklearnit.vaeloria.mob;

import io.github.ducklearnit.vaeloria.core.Balance.Rank;
import io.github.ducklearnit.vaeloria.core.Element;
import java.util.List;

/** Mọi loại quái: hình, tốc độ, hạng và bộ đòn. Số máu và công tính từ cấp ở {@link io.github.ducklearnit.vaeloria.core.Balance}. */
public enum MobKind {
    DESERTER("Lính Đào Ngũ Kiếm Ngắn", Look.HUMAN, "deserter", 0.6f, 1.9f, 0.27, Rank.NORMAL, "vaeloria:apprentice_sword", 40,
            Move.slash("chem", 13, 2.6), Move.heavy("bo", 22, 3.0)),
    DESERTER_ARCHER("Cung Thủ Trại Cướp", Look.HUMAN, "deserter_archer", 0.6f, 1.9f, 0.27, Rank.NORMAL, "bow", 30,
            Move.shot("ban", 22, 15, 1)),
    CULTIST("Tuần Tra Áo Tro", Look.HUMAN, "cultist", 0.6f, 1.9f, 0.25, Rank.NORMAL, "vaeloria:apprentice_sword", 35,
            Move.slash("chem", 15, 2.5), Move.drawn("cau_suong", 12, 1)),
    WOLF("Sói Rừng Phong", Look.WOLF, "maple_wolf", 0.9f, 1.0f, 0.34, Rank.NORMAL, null, 32,
            Move.slash("can", 11, 2.1), Move.charge("vo", 14, 6, 1)),
    TOMB_HUSK("Tàn Giáp Hầm Mộ", Look.HUMAN, "tomb_husk", 0.6f, 1.95f, 0.2, Rank.NORMAL, "vaeloria:deserter_cleaver", 50,
            Move.slash("chem", 18, 2.6), Move.heavy("bo", 26, 3.2)),
    BOAR("Lợn Rừng", Look.BOAR, "boar", 1.0f, 1.0f, 0.3, Rank.NORMAL, null, 45,
            Move.charge("huc", 16, 7, 1), Move.slash("hat", 12, 2.2)),
    CRAWLER("Đỉa Bùn Đầm Sậy", Look.LEECH, "leech", 0.95f, 0.9f, 0.25, Rank.NORMAL, null, 40,
            Move.slash("can", 14, 2.3), Move.charge("phong", 18, 5, 1)),
    REWEAVER("Người Dệt Lại", Look.HUMAN, "reweaver", 0.6f, 1.9f, 0.27, Rank.NORMAL, "vaeloria:whitestone_rapier", 32,
            Move.slash("dam", 13, 2.4), Move.drawn("soi_sang", 12, 2)),
    STONE_BOAR("Lợn Rừng Đá Cuội", Look.BOAR, "stone_boar", 1.7f, 1.7f, 0.3, Rank.ELITE, null, 120,
            Move.charge("huc", 18, 11, 1.2f), Move.slash("hat", 14, 3.0), Move.burst("giam", 26, 5)),
    MUD_TOAD("Cóc Bùn Cống Ngầm", Look.TOAD, "mud_toad", 2.3f, 1.8f, 0.24, Rank.ELITE, null, 120,
            Move.shot("phun_bun", 22, 14, 3), Move.slash("luoi", 15, 3.6), Move.charge("nhay_de", 20, 8, 1.2f), Move.burst("dap_bun", 28, 5.5)),
    IRON_HAWK("Ưng Cánh Sắt Cối Gió", Look.HAWK, "iron_hawk", 1.7f, 2.2f, 0.36, Rank.ELITE, null, 105,
            Move.charge("bo_nhao", 16, 13, 1.2f), Move.slash("mo", 12, 3.0), Move.shot("long_sat", 22, 15, 5), Move.burst("quat_gio", 26, 6)),
    THORN_STAG("Hươu Gai Phong Lâm", Look.STAG, "stag", 1.5f, 2.3f, 0.33, Rank.ELITE, null, 110,
            Move.charge("huc_gac", 18, 11, 1.2f), Move.slash("da", 14, 3.0), Move.burst("gai_dat", 26, 5.5)),
    RORIK("Rorik Hai Đao", Look.HUMAN, "rorik", 0.7f, 2.1f, 0.31, Rank.ELITE, "vaeloria:deserter_cleaver", 110,
            Move.slash("song_dao", 11, 2.8), Move.slash("song_dao_2", 9, 2.8), Move.heavy("bo_doi", 22, 3.6), Move.charge("lao", 14, 8, 1)),
    BROODMOTHER("Mẹ Bọ Đầm Lầy", Look.CRAWLER, "broodmother", 2.2f, 1.6f, 0.27, Rank.ELITE, null, 120,
            Move.slash("can", 14, 3.4), Move.shot("noc", 22, 14, 3), Move.burst("dap", 26, 5)),
    SERVITOR("Thạch Bộc", Look.GOLEM, "servitor", 1.3f, 2.5f, 0.22, Rank.ELITE, null, 130,
            Move.slash("tat", 18, 3.4), Move.burst("gia_dat", 28, 5)),
    VAELEN("Đội Trưởng Vaelen", Look.HUMAN, "vaelen", 0.7f, 2.05f, 0.27, Rank.BOSS, "vaeloria:oathbreaker", 160,
            Move.slash("tram", 18, 3.3), Move.slash("tram_nguoc", 16, 3.3), Move.charge("dam", 20, 9, 1.1f),
            Move.heavy("quet_bang", 25, 4.2), Move.burst("vong_bang", 54, 5.5)),
    GUARDIAN("Thạch Vệ Bạch Thành", Look.GOLEM, "guardian", 3.0f, 5.9f, 0.23, Rank.BOSS, null, 220,
            Move.slash("quet", 20, 5.4), new Move("nen", Shape.ARC, 18, 24, 6, 1.35f, true, 0),
            new Move("song_dia_chan", Shape.WAVE, 26, 34, 18, 1.3f, false, 0), new Move("da_roi", Shape.RAIN, 22, 40, 22, 1.1f, false, 7),
            Move.heavy("dap_doi", 26, 6), Move.charge("xo_toi", 22, 14, 1.1f)),
    /** Con hươu trong bài thử của Kaelen: tinh thể mọc trên sừng, bắn vỡ thì nó hết đau và bỏ đi. */
    SICK_STAG("Hươu Bệnh", Look.STAG, "sick_stag", 1.5f, 2.3f, 0.33, Rank.ELITE, null, 90,
            Move.charge("huc_gac", 20, 11, 1), Move.slash("da", 16, 3.0));

    public enum Look { HUMAN, BOAR, CRAWLER, STAG, GOLEM, WOLF, LEECH, TOAD, HAWK }

    /** WAVE: vòng chấn động lan dần ra ngoài. RAIN: đá rơi xuống những chỗ đã vẽ vòng trên sàn. */
    public enum Shape { ARC, SHOT, CHARGE, BURST, WAVE, RAIN }

    /**
     * @param windup số tick báo trước
     * @param parry  đòn viền trắng đỡ được, còn viền đỏ phải né
     * @param power  hệ số sát thương
     * @param shots  số viên đạn, chỉ dùng cho SHOT
     */
    public record Move(String id, Shape shape, int windup, int recover, double range, float power, boolean parry, int shots) {
        static Move slash(String id, int windup, double range) {
            return new Move(id, Shape.ARC, windup, 14, range, 1, true, 0);
        }

        static Move heavy(String id, int windup, double range) {
            return new Move(id, Shape.ARC, windup, 22, range, 1.5f, false, 0);
        }

        /** Đòn phải vẽ nét rồi mới ra: lâu hơn và nặng hơn, pháp sư vẽ nét khắc hệ thì tan giữa chừng. */
        static Move drawn(String id, double range, int shots) {
            return new Move(id, Shape.SHOT, 46, 24, range, 1.15f, true, shots);
        }

        static Move shot(String id, int windup, double range, int shots) {
            return new Move(id, Shape.SHOT, windup, 24, range, 0.9f, true, shots);
        }

        static Move charge(String id, int windup, double range, float power) {
            return new Move(id, Shape.CHARGE, windup, 24, range, power, true, 0);
        }

        static Move burst(String id, int windup, double range) {
            return new Move(id, Shape.BURST, windup, 30, range, 1.5f, false, 0);
        }
    }

    public final String title;
    public final Look look;
    public final String skin;
    public final float width;
    public final float height;
    public final double speed;
    public final Rank rank;
    public final String hand;
    public final float poise;
    public final List<Move> moves;

    MobKind(String title, Look look, String skin, float width, float height, double speed, Rank rank, String hand, float poise, Move... moves) {
        this.title = title;
        this.look = look;
        this.skin = skin;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.rank = rank;
        this.hand = hand;
        this.poise = poise;
        this.moves = List.of(moves);
    }

    /** Hệ trong người con quái, null là không theo hệ nào. */
    public Element element() {
        return switch (this) {
            case CULTIST, VAELEN -> Element.ICE;
            case IRON_HAWK -> Element.WIND;
            default -> null;
        };
    }

    /** Chiêu này có vẽ nét trước khi ra không. */
    public boolean draws(Move move) {
        return switch (this) {
            case CULTIST -> move.id().equals("cau_suong");
            case REWEAVER -> move.id().equals("soi_sang");
            case VAELEN -> move.id().equals("vong_bang");
            default -> false;
        };
    }

    /** Xác sống trong hầm mộ, sợ ánh sáng. */
    public boolean undead() {
        return this == TOMB_HUSK;
    }

    /** Mặc hoặc mọc đầy sắt nên bị sét đánh đau hơn. */
    public boolean iron() {
        return this == IRON_HAWK || this == TOMB_HUSK || this == VAELEN;
    }

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
