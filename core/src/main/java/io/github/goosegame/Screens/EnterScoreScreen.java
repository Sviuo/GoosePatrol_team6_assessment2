package io.github.goosegame.Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Main;
import io.github.goosegame.Util.Button;
import io.github.goosegame.Util.ScreenUtil;
import io.github.goosegame.Util.InputTextBox;

/**
 * The user is sent here if there score beats a current leaderboard position. Interface for user to
 * pick their name for the leaderboard entry.
 */
public class EnterScoreScreen extends Screen {
    // Entry values for leaderboard
    private int score;
    private int time;

    // Values for text input box
    private float textBoxWidth = 0.3f;
    private float textBoxHeight = 0.1f;

    // Base x,y values for drawing
    private float x = WINDOW_WIDTH/2f;
    private float y = WINDOW_HEIGHT/2f;

    private int BORDER = (int)(15 * ScreenUtil.screenScale());
    private int GAP = (int)(50*ScreenUtil.screenScale()) + BORDER;

    private final String okTxt = "OK";

    private final Array<Button> buttons = new Array<>();
    private final Button okButton;
    private final InputTextBox typeButton;

    public EnterScoreScreen(Main game, int score, int time) {
        super(game);

        this.time = time;
        this.score = score;

        okButton = new Button(0.5f, 0.4f - textBoxHeight, BORDER, Color.OLIVE, okTxt, game);
        typeButton = new InputTextBox(0.5f, 0.4f - textBoxHeight/2f, BORDER, Color.OLIVE, textBoxWidth*Gdx.graphics.getWidth(), textBoxHeight*Gdx.graphics.getHeight(), 10, game);

        buttons.add(okButton);
        buttons.add(typeButton);

        Gdx.input.setInputProcessor(typeButton.getInputListener());
    }

    @Override
    public void render(float delta) {
        super.render(delta);

        for (Button button : buttons)
            button.update(mouseX, mouseY, delta);

        batch.begin();
        layout.setText(bigFont, "YOU WIN");
        bigFont.draw(batch, layout, WINDOW_WIDTH/2f - layout.width/2f, WINDOW_HEIGHT * 0.8f);
        layout.setText(smallFont, "You beat a leaderboard player!");
        smallFont.draw(batch, layout, WINDOW_WIDTH/2f - layout.width/2f, WINDOW_HEIGHT * 0.65f);
        layout.setText(smallFont, "Enter a name for the leaderboard");
        smallFont.draw(batch, layout, WINDOW_WIDTH/2f - layout.width/2f, WINDOW_HEIGHT * 0.65f - layout.height*3f);
        layout.setText(smallFont, "Names can be up to 10 characters");
        smallFont.draw(batch, layout, WINDOW_WIDTH/2 - layout.width/2f, WINDOW_HEIGHT * 0.65f - layout.height*6f);
        batch.end();

        typeButton.draw(shapeRenderer, batch);

        if (typeButton.isSelected()) {
            okButton.draw(shapeRenderer, batch);
            if (okButton.isActivated()) {
                game.getLeaderboard().updateLeaderboard(typeButton.getCurrentInput(), score, time);
                Gdx.input.setInputProcessor(null);
                game.switchScreen(new LeaderboardScreen(game));
                return;
            }
        }
    }
}

