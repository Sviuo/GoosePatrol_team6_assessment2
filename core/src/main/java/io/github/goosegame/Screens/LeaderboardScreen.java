package io.github.goosegame.Screens;

import com.badlogic.gdx.graphics.Color;
import io.github.goosegame.LeaderboardHandling.Leaderboard;
import io.github.goosegame.Main;
import io.github.goosegame.Util.Button;
import io.github.goosegame.Util.ScreenUtil;

public class LeaderboardScreen extends Screen {
    private Leaderboard leaderboard;

    private final Button mainMenuButton;
    private final String mainMenu = "Main Menu";
    private final float border = 12 * ScreenUtil.screenScale();
    private final float menuButtonX = border;
    private final float menuButtonY = border;

    public LeaderboardScreen(Main game) {
        super(game);
        leaderboard = game.getLeaderboard();
        mainMenuButton = new Button(menuButtonX, menuButtonY, border, Color.OLIVE, mainMenu, game);
    }

    @Override
    public void render(float delta) {
        super.render(delta);
        mainMenuButton.update(mouseX, mouseY, delta);
        mainMenuButton.draw(shapeRenderer, batch);



        if (mainMenuButton.isActivated()) game.setScreen(new MainMenuScreen(game));
    }
}
