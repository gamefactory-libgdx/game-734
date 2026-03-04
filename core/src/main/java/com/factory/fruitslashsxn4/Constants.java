package com.factory.fruitslashsxn4;

public class Constants {
    public static final float WORLD_WIDTH  = 480f;
    public static final float WORLD_HEIGHT = 854f;

    // Fruit settings
    public static final float FRUIT_RADIUS = 32f;
    public static final float GRAVITY = -700f;
    public static final float SPAWN_MIN_VEL_Y = 550f;
    public static final float SPAWN_MAX_VEL_Y = 950f;
    public static final float SPAWN_VX_RANGE = 180f;

    // Bomb settings
    public static final float BOMB_CHANCE = 0.18f;

    // Game rules
    public static final int MAX_LIVES = 3;
    public static final int POINTS_PER_FRUIT = 10;
    public static final float SPAWN_INTERVAL_INITIAL = 1.4f;
    public static final float SPAWN_INTERVAL_MIN    = 0.45f;
    public static final float GAME_SPEED_UP_RATE    = 0.015f;

    // UI
    public static final float FONT_SCALE_TITLE  = 4.0f;
    public static final float FONT_SCALE_LARGE  = 2.5f;
    public static final float FONT_SCALE_MEDIUM = 1.8f;
    public static final float FONT_SCALE_SMALL  = 1.4f;
    public static final float BTN_WIDTH  = 260f;
    public static final float BTN_HEIGHT = 65f;
    public static final float BTN_PAD    = 18f;

    // Particle settings
    public static final int   PARTICLES_PER_FRUIT = 8;
    public static final float PARTICLE_LIFE       = 0.45f;
    public static final float PARTICLE_SPEED_MIN  = 60f;
    public static final float PARTICLE_SPEED_MAX  = 220f;

    // Persistence
    public static final String PREFS_NAME         = "FruitSlashPrefs";
    public static final String PREF_HIGH_SCORE    = "highScore";
    public static final String PREF_MUSIC_ENABLED = "musicEnabled";
    public static final String PREF_SFX_ENABLED   = "sfxEnabled";
    public static final String PREF_SCORE_PREFIX  = "score_";
    public static final int    LEADERBOARD_SIZE   = 10;

    // Asset paths
    public static final String BG_MAIN          = "backgrounds/bg_main.png";
    public static final String FRUIT_APPLE      = "ui/fruit_apple.png";
    public static final String FRUIT_ORANGE     = "ui/fruit_orange.png";
    public static final String FRUIT_WATERMELON = "ui/fruit_watermelon.png";
    public static final String FRUIT_BANANA     = "ui/fruit_banana.png";
    public static final String FRUIT_GRAPE      = "ui/fruit_grape.png";
    public static final String FRUIT_LEMON      = "ui/fruit_lemon.png";
    public static final String BOMB             = "ui/bomb.png";
    public static final String HEART_FULL       = "ui/heart_full.png";
    public static final String HEART_EMPTY      = "ui/heart_empty.png";
    public static final String PIXEL            = "ui/pixel.png";
    public static final String PARTICLE         = "ui/particle.png";
    public static final String BTN_BG           = "ui/btn_bg.png";

    // Fruit type indices
    public static final int TYPE_APPLE      = 0;
    public static final int TYPE_ORANGE     = 1;
    public static final int TYPE_WATERMELON = 2;
    public static final int TYPE_BANANA     = 3;
    public static final int TYPE_GRAPE      = 4;
    public static final int TYPE_LEMON      = 5;
    public static final int TYPE_BOMB       = 6;
    public static final int FRUIT_TYPE_COUNT = 6;

    public static final String[] FRUIT_ASSET_KEYS = {
        FRUIT_APPLE, FRUIT_ORANGE, FRUIT_WATERMELON,
        FRUIT_BANANA, FRUIT_GRAPE, FRUIT_LEMON, BOMB
    };
}
