package com.factory.fruitslashsxn4;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.factory.fruitslashsxn4.screens.SplashScreen;

public class MainGame extends Game {
    public SpriteBatch batch;
    public AssetManager assets;

    @Override
    public void create() {
        Gdx.app.log("FruitSlash", "Game starting");
        batch  = new SpriteBatch();
        assets = new AssetManager();
        setScreen(new SplashScreen(this));
    }

    @Override
    public void dispose() {
        batch.dispose();
        assets.dispose();
    }
}
