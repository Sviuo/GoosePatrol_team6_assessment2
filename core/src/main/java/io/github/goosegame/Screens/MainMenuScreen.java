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

    private int border = (int)(15 * ScreenUtil.screenScale());

    private final String title = "GOOSE GAME";
    private final String exitTxt = "Exit";
    private final String lbTxt = "Leaderboard";
    private final String playTxt = "Play";

    private final int GAP = (int)(120*ScreenUtil.screenScale()) + border;

    private final Array<Button> buttons = new Array<>();
    private final Button exitButton;
    private final Button LBButton;
    private final Button playButton;

    public MainMenuScreen(Main game) {
        super(game);

        playButton = new Button(x, y, border, Color.OLIVE, playTxt, game);
        LBButton = new Button(x, y, border, Color.OLIVE, lbTxt, game);
        exitButton = new Button(x, y, border, Color.OLIVE, exitTxt, game);

        buttons.add(playButton);
        buttons.add(LBButton);
        buttons.add(exitButton);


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
        bigFont.draw(batch, layout, x - layout.width/2f, y + layout.height*1.4f);
        batch.end();

        for (Button button : buttons) {
            y -= GAP * ScreenUtil.screenScale();
            button.newPos(x - button.getWidth()/2f, y);
            button.draw(shapeRenderer, batch);
        }

        if (exitButton.isActivated())
            Gdx.app.exit();

        if (playButton.isActivated())
            game.setScreen(new GameScreen(game));

        if (LBButton.isActivated()) {
            game.setScreen(new LeaderboardScreen(game));
        }

    }
}
