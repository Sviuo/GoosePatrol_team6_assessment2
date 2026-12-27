package io.github.goosegame.Screens;

import com.badlogic.gdx.graphics.Color;
import io.github.goosegame.Main;
import io.github.goosegame.Util.Button;
import io.github.goosegame.Util.ScreenUtil;

public class GameOverScreen extends Screen {

    private final Button playButton;
    private final Button mainMenuButton;

    private int border = (int)(15 * ScreenUtil.screenScale());

    private final String reason;

    public GameOverScreen(Main game, String n_reason) {
        super(game);
        reason = n_reason;

        playButton = new Button(0.5f, 0.35f, border, Color.OLIVE, "Play", game);
        mainMenuButton = new Button(0.5f, 0.28f, border, Color.OLIVE, "Main Menu", game);
    }

    @Override
    public void render(float delta) {
        super.render(delta);

        playButton.update(mouseX, mouseY, delta);
        mainMenuButton.update(mouseX, mouseY, delta);

        batch.begin();
        layout.setText(bigFont, "GAME OVER");
        bigFont.draw(batch, layout, WINDOW_WIDTH /2f - layout.width/2f, WINDOW_HEIGHT /2f + layout.height);
        layout.setText(smallFont, reason);
        smallFont.draw(batch, layout, WINDOW_WIDTH /2f - layout.width/2f, WINDOW_HEIGHT /2f - layout.height);
        batch.end();

        playButton.draw(shapeRenderer, batch);
        mainMenuButton.draw(shapeRenderer, batch);


        if (playButton.isActivated()) {
            game.switchScreen(new GameScreen(game));
            return;
        }

        if (mainMenuButton.isActivated()) {
            game.switchScreen(new MainMenuScreen(game));
        }
    }
}

