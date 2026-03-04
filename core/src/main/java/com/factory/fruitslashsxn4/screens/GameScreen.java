package com.factory.fruitslashsxn4.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.factory.fruitslashsxn4.Constants;
import com.factory.fruitslashsxn4.MainGame;
import com.factory.fruitslashsxn4.ScoreHelper;

public class GameScreen implements Screen {

    // ---- Inner data classes ----
    private static class Fruit {
        float x, y, vx, vy;
        int type;
        boolean slashed, missed;

        Fruit(float x, float y, float vx, float vy, int type) {
            this.x = x; this.y = y;
            this.vx = vx; this.vy = vy;
            this.type = type;
        }
        boolean isBomb() { return type == Constants.TYPE_BOMB; }
    }

    private static class Particle {
        float x, y, vx, vy, life, maxLife;
        int fruitType;

        Particle(float x, float y, float vx, float vy, int fruitType) {
            this.x = x; this.y = y; this.vx = vx; this.vy = vy;
            this.fruitType = fruitType;
            this.life = this.maxLife = Constants.PARTICLE_LIFE;
        }
    }

    private static class ScorePopup {
        float x, y, life;
        int score;
        ScorePopup(float x, float y, int score) {
            this.x = x; this.y = y; this.score = score; this.life = 1.0f;
        }
    }

    // ---- Fields ----
    private final MainGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final Stage stage;
    private final ShapeRenderer shapeRenderer;
    private final BitmapFont hudFont;
    private final BitmapFont scorePopupFont;
    private final GlyphLayout layout;

    private final Texture bg;
    private final Texture[] fruitTextures;   // index = fruit type
    private final Texture heartFull;
    private final Texture heartEmpty;
    private final Texture particleTex;

    private final Array<Fruit>      fruits      = new Array<>();
    private final Array<Particle>   particles   = new Array<>();
    private final Array<ScorePopup> scorePopups = new Array<>();

    private int   score;
    private int   lives;
    private float spawnTimer;
    private float spawnInterval;
    private boolean gameOver;

    // Slice input
    private final Vector2 sliceStart  = new Vector2();
    private final Vector2 sliceEnd    = new Vector2();
    private boolean isTouching;
    private boolean hasMoved;

    // HUD pause button
    private TextButton pauseBtn;

    public GameScreen(MainGame game) {
        this.game = game;
        camera        = new OrthographicCamera();
        viewport      = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage         = new Stage(viewport, game.batch);
        shapeRenderer = new ShapeRenderer();
        layout        = new GlyphLayout();

        hudFont = new BitmapFont();
        hudFont.getData().setScale(Constants.FONT_SCALE_LARGE);
        hudFont.setColor(Color.WHITE);

        scorePopupFont = new BitmapFont();
        scorePopupFont.getData().setScale(Constants.FONT_SCALE_MEDIUM);
        scorePopupFont.setColor(Color.YELLOW);

        bg           = game.assets.get(Constants.BG_MAIN, Texture.class);
        heartFull    = game.assets.get(Constants.HEART_FULL, Texture.class);
        heartEmpty   = game.assets.get(Constants.HEART_EMPTY, Texture.class);
        particleTex  = game.assets.get(Constants.PARTICLE, Texture.class);

        fruitTextures = new Texture[Constants.FRUIT_ASSET_KEYS.length];
        for (int i = 0; i < fruitTextures.length; i++) {
            fruitTextures[i] = game.assets.get(Constants.FRUIT_ASSET_KEYS[i], Texture.class);
        }

        score         = 0;
        lives         = Constants.MAX_LIVES;
        spawnInterval = Constants.SPAWN_INTERVAL_INITIAL;
        spawnTimer    = 0.5f;
        gameOver      = false;

        buildHUD();

        InputMultiplexer mux = new InputMultiplexer();
        mux.addProcessor(stage);
        mux.addProcessor(new SliceInput());
        Gdx.input.setInputProcessor(mux);
    }

    private void buildHUD() {
        float cx = Constants.WORLD_WIDTH / 2f;
        Texture pixel = game.assets.get(Constants.PIXEL, Texture.class);
        TextureRegionDrawable base = new TextureRegionDrawable(new TextureRegion(pixel));

        BitmapFont pf = new BitmapFont();
        pf.getData().setScale(Constants.FONT_SCALE_MEDIUM);

        TextButton.TextButtonStyle ps = new TextButton.TextButtonStyle();
        ps.font      = pf;
        ps.fontColor = Color.WHITE;
        ps.up        = base.tint(new Color(0.2f, 0.2f, 0.5f, 0.85f));
        ps.down      = base.tint(new Color(0.1f, 0.1f, 0.35f, 0.85f));

        pauseBtn = new TextButton("II", ps);
        pauseBtn.setSize(60f, 50f);
        pauseBtn.setPosition(Constants.WORLD_WIDTH - 70f, Constants.WORLD_HEIGHT - 65f);
        pauseBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) {
                game.setScreen(new PauseScreen(game, GameScreen.this));
            }
        });
        stage.addActor(pauseBtn);
    }

    // ---- Game logic ----
    private void update(float delta) {
        if (gameOver) return;

        spawnTimer -= delta;
        if (spawnTimer <= 0f) {
            spawnFruit();
            spawnInterval = Math.max(Constants.SPAWN_INTERVAL_MIN,
                spawnInterval - Constants.GAME_SPEED_UP_RATE);
            spawnTimer = spawnInterval;
        }

        for (int i = fruits.size - 1; i >= 0; i--) {
            Fruit f = fruits.get(i);
            f.x  += f.vx  * delta;
            f.y  += f.vy  * delta;
            f.vy += Constants.GRAVITY * delta;

            if (!f.slashed && !f.missed && f.y < -Constants.FRUIT_RADIUS * 2.5f) {
                f.missed = true;
                if (!f.isBomb()) {
                    lives--;
                }
            }
            if (f.slashed || f.missed) fruits.removeIndex(i);
        }

        for (int i = particles.size - 1; i >= 0; i--) {
            Particle p = particles.get(i);
            p.x += p.vx * delta;
            p.y += p.vy * delta;
            p.y += Constants.GRAVITY * 0.15f * delta; // gentle fall
            p.life -= delta;
            if (p.life <= 0f) particles.removeIndex(i);
        }

        for (int i = scorePopups.size - 1; i >= 0; i--) {
            ScorePopup sp = scorePopups.get(i);
            sp.y   += 80f * delta;
            sp.life -= delta;
            if (sp.life <= 0f) scorePopups.removeIndex(i);
        }

        if (lives <= 0 && !gameOver) triggerGameOver();
    }

    private void spawnFruit() {
        int count = MathUtils.random(1, 2); // 1 or 2 fruits per wave
        for (int k = 0; k < count; k++) {
            float x  = MathUtils.random(Constants.FRUIT_RADIUS + 20f,
                Constants.WORLD_WIDTH - Constants.FRUIT_RADIUS - 20f);
            float vy = MathUtils.random(Constants.SPAWN_MIN_VEL_Y, Constants.SPAWN_MAX_VEL_Y);
            float vx = MathUtils.random(-Constants.SPAWN_VX_RANGE, Constants.SPAWN_VX_RANGE);

            int type;
            if (MathUtils.random() < Constants.BOMB_CHANCE) {
                type = Constants.TYPE_BOMB;
            } else {
                type = MathUtils.random(0, Constants.FRUIT_TYPE_COUNT - 1);
            }
            fruits.add(new Fruit(x, -Constants.FRUIT_RADIUS, vx, vy, type));
        }
    }

    private void processSlice(float x1, float y1, float x2, float y2) {
        for (int i = fruits.size - 1; i >= 0; i--) {
            Fruit f = fruits.get(i);
            if (f.slashed || f.missed) continue;
            if (lineIntersectsCircle(x1, y1, x2, y2, f.x, f.y, Constants.FRUIT_RADIUS)) {
                if (f.isBomb()) {
                    triggerGameOver();
                    return;
                }
                f.slashed = true;
                score += Constants.POINTS_PER_FRUIT;
                spawnParticles(f);
                scorePopups.add(new ScorePopup(f.x, f.y, Constants.POINTS_PER_FRUIT));
            }
        }
    }

    private void spawnParticles(Fruit f) {
        for (int i = 0; i < Constants.PARTICLES_PER_FRUIT; i++) {
            float angle = MathUtils.random(0f, MathUtils.PI2);
            float speed = MathUtils.random(Constants.PARTICLE_SPEED_MIN, Constants.PARTICLE_SPEED_MAX);
            particles.add(new Particle(f.x, f.y,
                MathUtils.cos(angle) * speed,
                MathUtils.sin(angle) * speed,
                f.type));
        }
    }

    private void triggerGameOver() {
        gameOver = true;
        ScoreHelper.saveScore(score);
        game.setScreen(new GameOverScreen(game, score));
    }

    private static boolean lineIntersectsCircle(
            float x1, float y1, float x2, float y2,
            float cx, float cy, float r) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float fx = x1 - cx;
        float fy = y1 - cy;
        float a = dx * dx + dy * dy;
        if (a == 0f) return false;
        float b = 2f * (fx * dx + fy * dy);
        float c = fx * fx + fy * fy - r * r;
        float disc = b * b - 4f * a * c;
        if (disc < 0f) return false;
        disc = (float) Math.sqrt(disc);
        float t1 = (-b - disc) / (2f * a);
        float t2 = (-b + disc) / (2f * a);
        return (t1 >= 0f && t1 <= 1f) || (t2 >= 0f && t2 <= 1f) || (t1 < 0f && t2 > 1f);
    }

    // ---- Rendering ----
    @Override
    public void render(float delta) {
        update(delta);

        Gdx.gl.glClearColor(0.05f, 0.05f, 0.12f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();

        // Background
        game.batch.draw(bg, 0f, 0f, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);

        // Fruits
        for (int i = 0; i < fruits.size; i++) {
            Fruit f = fruits.get(i);
            Texture tex = fruitTextures[f.type];
            float r = Constants.FRUIT_RADIUS;
            game.batch.draw(tex, f.x - r, f.y - r, r * 2f, r * 2f);
        }

        // Particles
        for (int i = 0; i < particles.size; i++) {
            Particle p = particles.get(i);
            float alpha = p.life / p.maxLife;
            float size  = 18f * alpha + 4f;
            game.batch.setColor(1f, 1f, 1f, alpha);
            Texture tex = fruitTextures[Math.min(p.fruitType, Constants.FRUIT_TYPE_COUNT - 1)];
            game.batch.draw(tex, p.x - size / 2f, p.y - size / 2f, size, size);
        }
        game.batch.setColor(Color.WHITE);

        // Score popups
        for (int i = 0; i < scorePopups.size; i++) {
            ScorePopup sp = scorePopups.get(i);
            float alpha = sp.life;
            scorePopupFont.setColor(1f, 1f, 0f, alpha);
            scorePopupFont.draw(game.batch, "+" + sp.score, sp.x, sp.y);
        }

        // HUD: score
        String scoreTxt = "Score: " + score;
        hudFont.draw(game.batch, scoreTxt, 14f, Constants.WORLD_HEIGHT - 14f);

        // HUD: lives
        float hx = 14f;
        float hy = Constants.WORLD_HEIGHT - 70f;
        for (int i = 0; i < Constants.MAX_LIVES; i++) {
            Texture h = (i < lives) ? heartFull : heartEmpty;
            game.batch.draw(h, hx + i * 38f, hy, 32f, 32f);
        }

        game.batch.end();

        // Slice trail
        if (isTouching && hasMoved) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            shapeRenderer.setProjectionMatrix(camera.combined);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(1f, 1f, 0.4f, 0.75f);
            shapeRenderer.rectLine(sliceStart.x, sliceStart.y,
                                   sliceEnd.x,   sliceEnd.y, 4f);
            shapeRenderer.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }

        stage.act(delta);
        stage.draw();
    }

    // ---- Input ----
    private class SliceInput extends InputAdapter {
        @Override
        public boolean touchDown(int sx, int sy, int pointer, int button) {
            Vector2 w = viewport.unproject(new Vector2(sx, sy));
            sliceStart.set(w);
            sliceEnd.set(w);
            isTouching = true;
            hasMoved   = false;
            return false;
        }

        @Override
        public boolean touchDragged(int sx, int sy, int pointer) {
            if (!isTouching) return false;
            Vector2 w = viewport.unproject(new Vector2(sx, sy));
            processSlice(sliceEnd.x, sliceEnd.y, w.x, w.y);
            sliceEnd.set(w);
            hasMoved = true;
            return false;
        }

        @Override
        public boolean touchUp(int sx, int sy, int pointer, int button) {
            isTouching = false;
            hasMoved   = false;
            return false;
        }

        @Override
        public boolean keyDown(int keycode) {
            if (keycode == Input.Keys.BACK) {
                game.setScreen(new MainMenuScreen(game));
                return true;
            }
            return false;
        }
    }

    @Override public void show()   {
        InputMultiplexer mux = new InputMultiplexer();
        mux.addProcessor(stage);
        mux.addProcessor(new SliceInput());
        Gdx.input.setInputProcessor(mux);
    }
    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        stage.dispose();
        shapeRenderer.dispose();
        hudFont.dispose();
        scorePopupFont.dispose();
    }
}
