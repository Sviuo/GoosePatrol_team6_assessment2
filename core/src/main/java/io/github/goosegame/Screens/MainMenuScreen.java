package io.github.goosegame.Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Main;
import io.github.goosegame.Util.Button;
import io.github.goosegame.Util.ScreenUtil;

public class MainMenuScreen extends Screen {

    private float x = WINDOW_WIDTH/2f;
    private float y = WINDOW_HEIGHT/2f;

    private int border = 7;

    private String title = "GOOSE GAME";
    private String exitTxt = "Exit";
    private String lbTxt = "Leaderboard";
    private String playTxt = "Play";
    private String achieveTxt = "Achievements";

    private int gap = 60 + border;

    private final Array<Button> buttons = new Array<>();
    private final Button exitButton;
    private final Button LBButton;
    private final Button playButton;
    private final Button achievementButton;

    public MainMenuScreen(Main game) {
        super(game);

        playButton = new Button(x, y,7, Color.GREEN, playTxt, game);
        LBButton = new Button(x, y, 7, Color.GREEN, lbTxt, game);
        achievementButton = new Button(x, y, 7, Color.GREEN, achieveTxt, game);
        exitButton = new Button(x, y, 7, Color.GREEN, exitTxt, game);

        buttons.add(exitButton);
        buttons.add(LBButton);
        buttons.add(playButton);
        buttons.add(achievementButton);

    }

    @Override
    public void render(float delta) {
        super.render(delta);
        float x = WINDOW_WIDTH/2f;
        float y = WINDOW_HEIGHT/2f;

        for (Button button : buttons)
            button.update(mouseX, mouseY, delta);

        batch.begin();
        //places text above the screen center Y
        layout.setText(bigFont, title);
        bigFont.draw(batch, layout, x - layout.width/2f, y + layout.height);
        batch.end();

        for (Button button : buttons) {
            y -= gap * ScreenUtil.screenScale();
            button.newPos(x - button.getWidth()/2f, y);
            button.draw(shapeRenderer, batch);
        }

        if (exitButton.isActivated())
            Gdx.app.exit();

        if (playButton.isActivated())
            game.setScreen(new GameScreen(game));

        if (LBButton.isActivated()) {
            // go to leaderboard W.I.P
        }

        if (achievementButton.isActivated()) {
            // got to achievements W.I.P
        }


    }
}
