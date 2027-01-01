package io.github.ducklearnit.vaeloria.client.fx;

/** Thứ tự ô trong textures/fx/sprites.png. Do tools/art/fx.py sinh ra. */
enum Sprite {
    GLOW, CORE, GLINT, FLARE, DOT, NEEDLE, RING, SHOCK, FLAME0, FLAME1, FLAME2, FLAME3, SMOKE0, SMOKE1, SMOKE2, EMBER, SHARD0, SHARD1, SHARD2, FLAKE0, FLAKE1, MIST, BITS, CRACK, CRESCENT0, CRESCENT1, CURL, WHIFF, DROP, BUBBLE, FOAM, CROWN, CHIP0, CHIP1, CHIP2, LEAF0, LEAF1, LEAF2, PETAL, POLLEN, ARC0, ARC1, ARC2, RAYS, HEX, FEATHER, SUN, SCORCH, SOFT, DRIP, WALL, SKULL, HOOF, PAW, BOOT, SLIME;

    static final int COLUMNS = 16;
    static final int ROWS = 8;
    final float u0 = ordinal() % COLUMNS / (float) COLUMNS;
    final float v0 = ordinal() / COLUMNS / (float) ROWS;
}
