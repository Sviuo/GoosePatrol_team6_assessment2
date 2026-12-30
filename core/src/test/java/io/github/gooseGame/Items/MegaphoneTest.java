// No test fail as of 20/12/26, radius shrinking bug and diagonal bug both fixed in new code

package io.github.gooseGame.Items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import io.github.goosegame.Items.Megaphone;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MegaphoneTest {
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
    private Megaphone megaphone;

    // no graphics in headless so stub GL otherwise textures crash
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
        megaphone = new Megaphone(500, 500, player, inventory, table, null);
        inventory.addItem(megaphone, 1);
    }

    // Spawn a goose at x, y and add it to the geese
    private Goose spawnGooseAt(float x, float y) {
        Goose goose = new Goose(x, y, 1f, 1920, 1080, player, gooseToward, gooseAway, gooseLeft, gooseRight);
        geese.add(goose);
        return goose;
    }

    // Build the entity table the megaphone uses to find nearby geese
    private void buildEntityTable() {
        table.rebuild(player, geese);
    }

    // Test megaphone is placed at coords player is
    @Test
    void useItemPlacesMegaphoneAtPlayer() {
        player.setCentreX(300);
        player.setCentreY(400);
        megaphone.useItem();
        assertEquals(300f, megaphone.getPlacedX(), 0.001f, "player at x 300 uses megaphone, megaphone is placed at x 300");
    }

    // Test using the megaphone uses megaphone (add 1 item to used list)
    @Test
    void useItemCountsAsItemUsed() {
        megaphone.useItem();
        assertEquals(1, player.getItemUsedCount(), "megaphone used once results in 1 item used");
    }

    // Test using the megaphone takes it out of the inventory
    @Test
    void useItemLeavesNoneInInventory() {
        megaphone.useItem();
        assertEquals(0, megaphone.getAmount(), "1 megaphone used, 0 left in inventory");
    }

    // Test goose close to the megaphone gets scared
    @Test
    void megaphoneScaresGooseInsideRadius() {
        Goose goose = spawnGooseAt(550, 500);
        buildEntityTable();
        megaphone.useItem();
        megaphone.update(0.1f);
        assertTrue(goose.isScared(), "goose 50 from megaphone, radius 120, goose scared");
    }

    // Test goose far from the megaphone is not scared
    @Test
    void megaphoneDoesNotScareGooseFarAway() {
        Goose goose = spawnGooseAt(900, 500);
        buildEntityTable();
        megaphone.useItem();
        megaphone.update(0.1f);
        assertFalse(goose.isScared(), "goose 400 from megaphone, radius 120, goose not scared");
    }

    // Test goose just outside the radius on a diagonal is not scared
    @Test
    void megaphoneDoesNotScareGooseJustOutsideRadiusDiagonally() {
        Goose goose = spawnGooseAt(600, 600);
        buildEntityTable();
        megaphone.useItem();
        megaphone.update(0.1f);
        assertFalse(goose.isScared(), "goose 141 from megaphone on diagonal, radius 120. goose not scared");
    }

    // Test megaphone is still placed just before its 2 seconds time run out
    @Test
    void megaphoneStillPlacedJustBeforeTwoSeconds() {
        buildEntityTable();
        megaphone.useItem();
        megaphone.update(1.9f);
        megaphone.update(0.01f);
        assertTrue(megaphone.isOnFloor(), "megaphone placed, 1.91s (1.9+0.01) passed, mp still placed");
    }

    // Test megaphone is used up just after its 2 seconds run out
    @Test
    void megaphoneUsedUpJustAfterTwoSeconds() {
        buildEntityTable();
        megaphone.useItem();
        megaphone.update(2.1f);
        megaphone.update(0.01f);
        assertFalse(megaphone.isOnFloor(), "megaphone placed, 2.11s passed, used up");
    }
}
