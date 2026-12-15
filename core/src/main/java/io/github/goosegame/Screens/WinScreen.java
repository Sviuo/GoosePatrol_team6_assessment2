package io.github.goosegame.Screens;

import io.github.goosegame.Main;
import io.github.goosegame.Util.InputControls;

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
        bigFont.draw(batch, layout, WINDOW_WIDTH /2f - layout.width/2f, WINDOW_HEIGHT /2f - layout.height*3);

        batch.end();

        InputControls.screenInputs(game, this, new GameScreen(game), viewport, true, true);
    }

    @Override
    public void dispose() {
        super.dispose();
    }
}
