package io.github.goosegame.Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.Input;
import io.github.goosegame.Main;


public class GameOverScreen extends ScreenAdapter {

    private final SpriteBatch batch;
    private final BitmapFont font;
    private final Main game;
    private final String reason;

    public GameOverScreen(Main game, String n_reason) {
        this.game = game;
        reason = n_reason;
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(2);
    }
    @Override
    public void render(float delta) {

        Gdx.gl.glClearColor(0/255f, 0/255f, 0/255f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.begin();
        font.getData().setScale(3);
        font.draw(batch, "GAME OVER", Gdx.graphics.getWidth() * 0.38f, Gdx.graphics.getHeight() * 0.6f);
        font.getData().setScale(1.5f);
        font.draw(batch, reason, Gdx.graphics.getWidth() * 0.38f, Gdx.graphics.getHeight() * 0.5f);
        font.draw(batch, "Press ENTER to play again", Gdx.graphics.getWidth() * 0.38f, Gdx.graphics.getHeight() * 0.4f);
        batch.end();

        // Restart game when Enter is pressed
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            game.setScreen(new GameScreen(game));
            dispose();
        }
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
    }
}
