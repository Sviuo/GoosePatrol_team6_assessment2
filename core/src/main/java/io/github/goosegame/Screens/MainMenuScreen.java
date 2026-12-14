package io.github.goosegame.Screens;

import io.github.goosegame.Main;

public class MainMenuScreen extends Screen {

    public MainMenuScreen(Main game) {
        super(game);

    }

    @Override
    public void render(float delta) {
        super.render(delta);

        batch.begin();

        //places text above the screen center Y
        layout.setText(bigFont, "GOOSE GAME");
        bigFont.draw(batch, layout, WINDOW_WIDTH /2f - layout.width/2f, WINDOW_HEIGHT /2f + layout.height);

        //places text under the screen center Y
        layout.setText(smallFont, "Press ENTER to play");
        smallFont.draw(batch, layout, WINDOW_WIDTH /2f- layout.width/2f, WINDOW_HEIGHT /2f - layout.height);

        batch.end();

        screenFunctionality(new GameScreen(game));
    }


    @Override
    public void dispose() {
        super.dispose();
        batch.dispose();
        smallFont.dispose();
        bigFont.dispose();
    }
}
