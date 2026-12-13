package io.github.goosegame.Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.goosegame.Main;
import io.github.goosegame.Util.ScreenUtil;
import io.github.goosegame.Util.TextUtil;

public class MainMenuScreen extends ScreenAdapter {
    private final Viewport viewport;
    private final SpriteBatch batch;
    private final Main game;

    private float screenWidth;
    private float screenHeight;

    private final BitmapFont smallFont;
    private final BitmapFont bigFont;
    private final GlyphLayout layout;
    private final float lineSpacing = 20f;


    public MainMenuScreen(Main game) {
        viewport = new FitViewport(1920, 1080);
        screenHeight = viewport.getWorldHeight();
        screenWidth = viewport.getWorldWidth();

        this.game = game;
        batch = new SpriteBatch();

        layout = new GlyphLayout();
        smallFont = TextUtil.getFont(Color.WHITE, 35);
        bigFont = TextUtil.getFont(Color.WHITE, 100);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.2f, 0.5f, 0.3f, 1);
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);

        batch.begin();

        //places text above the screen center Y
        layout.setText(bigFont, "GOOSE GAME");
        bigFont.draw(batch, layout, screenWidth/2f - layout.width/2f, screenHeight/2f + layout.height);

        //places text under the screen center Y
        layout.setText(smallFont, "Press ENTER to play");
        smallFont.draw(batch, layout, screenWidth/2f- layout.width/2f, screenHeight/2f - layout.height/2f);

        batch.end();

        // Start game when Enter is pressed
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            game.setScreen(new GameScreen(game));
            dispose();
        }
        if(Gdx.input.isKeyJustPressed(Input.Keys.F11)) {
            ScreenUtil.toggleFullScreen((int)screenWidth, (int)screenHeight);
        }
    }


    @Override
    public void resize(int width, int height) {
        if(width <= 0 || height <= 0) return;
        viewport.update(width, height, true);
    }


    @Override
    public void dispose() {
        batch.dispose();
        smallFont.dispose();
        bigFont.dispose();
    }
}
