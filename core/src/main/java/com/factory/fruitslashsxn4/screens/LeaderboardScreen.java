package com.factory.fruitslashsxn4.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.factory.fruitslashsxn4.Constants;
import com.factory.fruitslashsxn4.MainGame;
import com.factory.fruitslashsxn4.ScoreHelper;

public class LeaderboardScreen implements Screen {
    private final MainGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final Stage stage;
    private final BitmapFont titleFont;
    private final BitmapFont btnFont;
    private final BitmapFont rowFont;
    private final GlyphLayout layout;
    private final Texture bg;
    private final int[] scores;

    public LeaderboardScreen(MainGame game) {
        this.game = game;
        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        layout   = new GlyphLayout();

        bg     = game.assets.get(Constants.BG_MAIN, Texture.class);
        scores = ScoreHelper.getTopScores();

        titleFont = new BitmapFont();
        titleFont.getData().setScale(Constants.FONT_SCALE_TITLE);
        titleFont.setColor(Color.YELLOW);

        btnFont = new BitmapFont();
        btnFont.getData().setScale(Constants.FONT_SCALE_LARGE);

        rowFont = new BitmapFont();
        rowFont.getData().setScale(Constants.FONT_SCALE_MEDIUM);
        rowFont.setColor(Color.WHITE);

        buildUI();
        Gdx.input.setInputProcessor(stage);
    }

    private void buildUI() {
        float cx = Constants.WORLD_WIDTH / 2f;
        Texture pixel = game.assets.get(Constants.PIXEL, Texture.class);
        TextureRegionDrawable base = new TextureRegionDrawable(new TextureRegion(pixel));

        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font      = btnFont;
        style.fontColor = Color.WHITE;
        style.up        = base.tint(new Color(0.45f, 0.15f, 0.55f, 1f));
        style.down      = base.tint(new Color(0.30f, 0.10f, 0.38f, 1f));

        TextButton btnMenu = new TextButton("MAIN MENU", style);
        btnMenu.setSize(Constants.BTN_WIDTH, Constants.BTN_HEIGHT);
        btnMenu.setPosition(cx - Constants.BTN_WIDTH / 2f, 45f);
        btnMenu.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) {
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(btnMenu);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.12f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();
        game.batch.draw(bg, 0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);

        String title = "TOP SCORES";
        layout.setText(titleFont, title);
        titleFont.draw(game.batch, title,
            Constants.WORLD_WIDTH / 2f - layout.width / 2f,
            Constants.WORLD_HEIGHT - 120f);

        float lineY = Constants.WORLD_HEIGHT - 240f;
        float lineH = 44f;
        Color[] rowColors = { Color.GOLD, Color.LIGHT_GRAY, new Color(0.8f, 0.5f, 0.2f, 1f) };

        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            if (i < rowColors.length) {
                rowFont.setColor(rowColors[i]);
            } else {
                rowFont.setColor(Color.WHITE);
            }
            String row = (i + 1) + ".  " + scores[i];
            layout.setText(rowFont, row);
            rowFont.draw(game.batch, row,
                Constants.WORLD_WIDTH / 2f - layout.width / 2f,
                lineY);
            lineY -= lineH;
        }

        game.batch.end();

        stage.act(delta);
        stage.draw();
    }

    @Override public void show() {
        Gdx.input.setInputProcessor(new com.badlogic.gdx.InputMultiplexer(stage,
            new com.badlogic.gdx.InputAdapter() {
                @Override public boolean keyDown(int k) {
                    if (k == Input.Keys.BACK) { game.setScreen(new MainMenuScreen(game)); return true; }
                    return false;
                }
            }));
    }
    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        stage.dispose();
        titleFont.dispose();
        btnFont.dispose();
        rowFont.dispose();
    }
}
