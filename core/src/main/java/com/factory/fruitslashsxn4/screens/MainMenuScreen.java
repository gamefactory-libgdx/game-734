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

public class MainMenuScreen implements Screen {
    private final MainGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final Stage stage;
    private final BitmapFont titleFont;
    private final BitmapFont btnFont;
    private final GlyphLayout layout;
    private final Texture bg;

    public MainMenuScreen(MainGame game) {
        this.game = game;
        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        layout   = new GlyphLayout();

        bg = game.assets.get(Constants.BG_MAIN, Texture.class);

        titleFont = new BitmapFont();
        titleFont.getData().setScale(Constants.FONT_SCALE_TITLE);
        titleFont.setColor(Color.YELLOW);

        btnFont = new BitmapFont();
        btnFont.getData().setScale(Constants.FONT_SCALE_LARGE);

        buildUI();

        Gdx.input.setInputProcessor(stage);
    }

    private TextButton makeBtn(String text, Color color) {
        Texture pixel = game.assets.get(Constants.PIXEL, Texture.class);
        TextureRegionDrawable base = new TextureRegionDrawable(new TextureRegion(pixel));

        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font      = btnFont;
        style.fontColor = Color.WHITE;
        style.up        = base.tint(color);
        style.down      = base.tint(color.cpy().mul(0.7f));

        TextButton btn = new TextButton(text, style);
        btn.setSize(Constants.BTN_WIDTH, Constants.BTN_HEIGHT);
        return btn;
    }

    private void buildUI() {
        float cx = Constants.WORLD_WIDTH / 2f;
        float startY = Constants.WORLD_HEIGHT / 2f - 20f;
        float gap    = Constants.BTN_HEIGHT + Constants.BTN_PAD;

        TextButton btnPlay = makeBtn("PLAY", new Color(0.15f, 0.55f, 0.20f, 1f));
        btnPlay.setPosition(cx - Constants.BTN_WIDTH / 2f, startY);
        btnPlay.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) {
                game.setScreen(new GameScreen(game));
            }
        });

        TextButton btnLeader = makeBtn("LEADERBOARD", new Color(0.15f, 0.35f, 0.75f, 1f));
        btnLeader.setPosition(cx - Constants.BTN_WIDTH / 2f, startY - gap);
        btnLeader.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) {
                game.setScreen(new LeaderboardScreen(game));
            }
        });

        TextButton btnSettings = makeBtn("SETTINGS", new Color(0.55f, 0.35f, 0.10f, 1f));
        btnSettings.setPosition(cx - Constants.BTN_WIDTH / 2f, startY - gap * 2);
        btnSettings.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) {
                game.setScreen(new SettingsScreen(game));
            }
        });

        TextButton btnHow = makeBtn("HOW TO PLAY", new Color(0.45f, 0.15f, 0.55f, 1f));
        btnHow.setPosition(cx - Constants.BTN_WIDTH / 2f, startY - gap * 3);
        btnHow.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) {
                game.setScreen(new HowToPlayScreen(game));
            }
        });

        stage.addActor(btnPlay);
        stage.addActor(btnLeader);
        stage.addActor(btnSettings);
        stage.addActor(btnHow);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.12f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();
        game.batch.draw(bg, 0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);

        String title = "FRUIT SLASH";
        layout.setText(titleFont, title);
        titleFont.draw(game.batch, title,
            Constants.WORLD_WIDTH / 2f - layout.width / 2f,
            Constants.WORLD_HEIGHT - 120f);

        game.batch.end();

        stage.act(delta);
        stage.draw();
    }

    @Override public void show()   { Gdx.input.setInputProcessor(stage); }
    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        stage.dispose();
        titleFont.dispose();
        btnFont.dispose();
    }
}
