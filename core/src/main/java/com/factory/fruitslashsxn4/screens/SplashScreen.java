package com.factory.fruitslashsxn4.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.factory.fruitslashsxn4.Constants;
import com.factory.fruitslashsxn4.MainGame;

public class SplashScreen implements Screen {
    private final MainGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final BitmapFont font;
    private final GlyphLayout layout;

    public SplashScreen(MainGame game) {
        this.game = game;
        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        font     = new BitmapFont();
        font.getData().setScale(Constants.FONT_SCALE_LARGE);
        layout   = new GlyphLayout();

        // Queue all assets
        for (String key : Constants.FRUIT_ASSET_KEYS) {
            game.assets.load(key, Texture.class);
        }
        game.assets.load(Constants.BG_MAIN,     Texture.class);
        game.assets.load(Constants.HEART_FULL,  Texture.class);
        game.assets.load(Constants.HEART_EMPTY, Texture.class);
        game.assets.load(Constants.PIXEL,       Texture.class);
        game.assets.load(Constants.PARTICLE,    Texture.class);
        game.assets.load(Constants.BTN_BG,      Texture.class);
    }

    @Override
    public void render(float delta) {
        if (game.assets.update()) {
            game.setScreen(new MainMenuScreen(game));
            return;
        }

        float progress = game.assets.getProgress();

        Gdx.gl.glClearColor(0.05f, 0.05f, 0.12f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();

        String title = "FRUIT SLASH";
        layout.setText(font, title);
        font.draw(game.batch, title,
            Constants.WORLD_WIDTH / 2f - layout.width / 2f,
            Constants.WORLD_HEIGHT / 2f + 60f);

        String loading = "Loading " + (int)(progress * 100) + "%";
        layout.setText(font, loading);
        font.draw(game.batch, loading,
            Constants.WORLD_WIDTH / 2f - layout.width / 2f,
            Constants.WORLD_HEIGHT / 2f - 20f);

        game.batch.end();
    }

    @Override public void show()   {}
    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        font.dispose();
    }
}
