package io.github.goosegame.Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.LeaderboardHandling.Leaderboard;
import io.github.goosegame.LeaderboardHandling.LeaderboardEntry;
import io.github.goosegame.Main;
import io.github.goosegame.Util.Button;
import io.github.goosegame.Util.ScreenUtil;

public class LeaderboardScreen extends Screen {
    private Leaderboard leaderboard;
    private final Array<LeaderboardEntry> entries;

    private float x;
    private float y;
    private final float GAP = 10f * ScreenUtil.screenScale();

    private final Button mainMenuButton;
    private final String mainMenu = "Main Menu";
    private final float border = 12f * ScreenUtil.screenScale();
    private final float menuButtonX = 0.1f;
    private final float menuButtonY = border/WINDOW_HEIGHT;


    public LeaderboardScreen(Main game) {
        super(game);
        leaderboard = game.getLeaderboard();
        mainMenuButton = new Button(menuButtonX, menuButtonY, border, Color.OLIVE, mainMenu, game);

        leaderboard.load();
        entries = leaderboard.getEntries();
    }

    @Override
    public void render(float delta) {
        super.render(delta);

        x = WINDOW_WIDTH * 0.5f;
        y = WINDOW_HEIGHT * 0.55f;

        mainMenuButton.update(mouseX, mouseY, delta);
        mainMenuButton.draw(shapeRenderer, batch);

        float width = WINDOW_WIDTH * 0.3f;
        float height = WINDOW_HEIGHT * 0.1f;
        x -= width/2f;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(game.getBannerColor());

        for (LeaderboardEntry entry : entries) {
            shapeRenderer.rect(x, y, width, height);
            y -= height + GAP;
        }
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        x = WINDOW_WIDTH * 0.5f;
        y = WINDOW_HEIGHT * 0.85f;

        batch.begin();
        layout.setText(bigFont, "Leaderboard");
        bigFont.draw(batch, layout, x - layout.width/2f, y + layout.height);

        x -= width/2f;
        x += border;
        y = WINDOW_HEIGHT * 0.55f + height;

        layout.setText(smallFont, "Name");
        y += layout.height;
        smallFont.draw(batch, layout, x, y + GAP/2f);
        x += width/3f;
        layout.setText(smallFont, "Score");
        smallFont.draw(batch, layout, x, y + GAP/2f);
        x += width/3f;
        layout.setText(smallFont, "Time");
        smallFont.draw(batch, layout, x, y + GAP/2f);

        y -= layout.height/2f + height/2f;
        for (LeaderboardEntry entry : entries) {
            x = WINDOW_WIDTH * 0.5f - width/2f + border;
            layout.setText(smallFont, entry.getName());
            smallFont.draw(batch, layout, x, y);
            x += width/3f;
            layout.setText(smallFont, Integer.toString(entry.getScore()));
            smallFont.draw(batch, layout, x, y);
            x += width/3f;
            layout.setText(smallFont, Integer.toString(entry.getTime()));
            smallFont.draw(batch, layout, x, y);
            y -= height + GAP;
        }

        batch.end();


        if (mainMenuButton.isActivated()) {
            game.switchScreen(new MainMenuScreen(game));
        }
    }

   private void drawEntry(LeaderboardEntry entry, float x, float y, SpriteBatch batch) {

   }
}
