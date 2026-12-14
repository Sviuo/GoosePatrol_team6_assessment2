package io.github.goosegame.Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import io.github.goosegame.Main;


public class WinScreen extends Screen {

    private final String reason;

    public WinScreen(Main game, String n_reason) {
        super(game);
        reason = n_reason;

    }
    @Override
    public void render(float delta) {
        super.render(delta);
        batch.begin();

        layout.setText(bigFont, "YOU WIN");
        bigFont.draw(batch, layout, WINDOW_WIDTH /2f - layout.width/2f, WINDOW_HEIGHT /2f + layout.height);
        layout.setText(smallFont, reason);
        bigFont.draw(batch, layout, WINDOW_WIDTH /2f - layout.width/2f, WINDOW_HEIGHT /2f - layout.height);
        layout.setText(smallFont, "Press ENTER to play again");
        bigFont.draw(batch, layout, WINDOW_WIDTH /2f - layout.width/2f, WINDOW_HEIGHT /2f - layout.height*2);

        batch.end();

        // Restart game when Enter is pressed
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            game.setScreen(new GameScreen(game));
            dispose();
        }
    }

    @Override
    public void dispose() {
        super.dispose();
    }
}
