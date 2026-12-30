// No test fail as of 20/12/26

package io.github.gooseGame.Items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Util.ObjectTable;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Items.Inventory;
import io.github.goosegame.Items.Seeds;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SeedsTest {
    private static Texture gooseToward;
    private static Texture gooseAway;
    private static Texture gooseLeft;
    private static Texture gooseRight;
    private static Texture playerIdle;
    private static Texture playerToward;
    private static Texture playerAway;
    private static Texture playerLeft;
    private static Texture playerRight;
    private Player player;
    private Array<Goose> geese;
    private ObjectTable table;
    private Seeds seeds;

    // no graphics in headless so stub GL otherwise font plus textures crash
    @BeforeAll
    static void setUpGdx() {
        new HeadlessApplication(new ApplicationAdapter() {});
        Gdx.gl = mock(GL20.class);
        Gdx.gl20 = Gdx.gl;
        gooseToward = new Texture("Entities/goose_towards.png");
        gooseAway = new Texture("Entities/goose_away.png");
        gooseLeft = new Texture("Entities/goose_walk_left.png");
        gooseRight = new Texture("Entities/goose_walk_right.png");
        playerIdle = new Texture("Entities/player_idle.png");
        playerToward = new Texture("Entities/player_towards.png");
        playerAway = new Texture("Entities/player_away.png");
        playerLeft = new Texture("Entities/player_walk_left.png");
        playerRight = new Texture("Entities/player_walk_right.png");
    }

    @BeforeEach
    void setUp() {
        geese = new Array<>();
        Inventory inventory = new Inventory(1, null);
        player = new Player(500, 500, 0.1f, 1920, 1080, inventory, playerIdle, playerToward, playerAway, playerLeft, playerRight);
        table = new ObjectTable(17, 30, 64f, player, geese, new Array<>());
        seeds = new Seeds(500, 500, player, inventory, table, null, null);
        inventory.addItem(seeds, 1);
    }

    // Test seeds get put down where player is
    @Test
    void seedsPlacedWherePlayerIs() {
        player.setCentreX(300);
        player.setCentreY(400);
        seeds.useItem();
        assertEquals(300f, seeds.getPlacedX(), 0.001f, "player at x 300, seeds at x 300");
    }

    // Test goose near the seeds go for seeds
    @Test
    void gooseNearSeedsGoesForThem() {
        Goose nearGoose = new Goose(550, 500, 1f, 1920, 1080, player, gooseToward, gooseAway, gooseLeft, gooseRight);
        geese.add(nearGoose);
        table.rebuild(player, geese);
        seeds.useItem();
        seeds.update(0.1f);
        assertSame(seeds, nearGoose.targetedItem, "goose 50 away, radius 120, goose go for seeds");
    }

    // Test seeds still down just before 6s up
    @Test
    void seedsStillDownBefore6s() {
        seeds.useItem();
        seeds.update(5.9f);
        seeds.update(0.01f);
        assertTrue(seeds.isOnFloor(), "5.91s after placing, seed still placed");
    }

    // Test seeds gone just after 6s up
    @Test
    void seedsGoneAfter6s() {
        seeds.useItem();
        seeds.update(6.1f);
        seeds.update(0.01f);
        assertFalse(seeds.isOnFloor(), "6.11s after placing, seed used up");
    }
}
