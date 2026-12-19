package io.github.goosegame.Screens;

import io.github.goosegame.Main;
import io.github.goosegame.Util.InputControls;

public class GameOverScreen extends Screen {

    private final String reason;

    public GameOverScreen(Main game, String n_reason) {
        super(game);
        reason = n_reason;
    }

    @Override
    public void render(float delta) {
        super.render(delta);

        batch.begin();
        layout.setText(bigFont, "GAME OVER");
        bigFont.draw(batch, layout, WINDOW_WIDTH /2f - layout.width/2f, WINDOW_HEIGHT /2f + layout.height);
        layout.setText(smallFont, reason);
        smallFont.draw(batch, layout, WINDOW_WIDTH /2f - layout.width/2f, WINDOW_HEIGHT /2f - layout.height);
        layout.setText(smallFont, "Press ENTER to play again");
        smallFont.draw(batch, layout, WINDOW_WIDTH /2f - layout.width/2f, WINDOW_HEIGHT /2f - layout.height*3);

        batch.end();

        screenFunctionality();
        if (InputControls.enterPressed()) {
            game.switchScreen(new GameScreen(game));
        }
    }

}

