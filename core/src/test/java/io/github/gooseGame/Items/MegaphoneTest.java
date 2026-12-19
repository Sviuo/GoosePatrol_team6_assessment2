// 1 test fails megaphoneDoesNotScareGooseJustOutsideRadiusDiagonally as of where team 9 left it
// not our fault, Test fail checked on Tyrnan's Linux Machine
// updated code: megaphoneScaresGooseInsideRadius fails, RADIUS is static so shrinks every new megaphone

package io.github.gooseGame.Items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.Mockito.mock;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.EntityTable;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Items.Inventory;
import io.github.goosegame.Items.Megaphone;
import io.github.goosegame.Screens.GameScreen;
import io.github.goosegame.Util.TiledOperations;
import io.github.goosegame.WorldObjects.WorldObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MegaphoneTest {
    private Player player;
    private Array<Goose> geese;
    private Array<WorldObject> worldObjects;
    private Inventory inventory;
    private Megaphone megaphone;

    // no graphics in headless so stub GL otherwise textures crash
    @BeforeAll
    static void setUpGdx() {
        new HeadlessApplication(new ApplicationAdapter() {});
        Gdx.gl = mock(GL20.class);
        Gdx.gl20 = Gdx.gl;
    }

    @BeforeEach
    void setUp() {
        // same as real map, 5x5 tiles, 384 tiles wide, 216 tiles tall
        TiledOperations.tile_w = 5;
        TiledOperations.tile_h = 5;
        TiledOperations.layer_w = 384;
        TiledOperations.layer_h = 216;

        GameScreen.WORLD_WIDTH = 1920;
        GameScreen.WORLD_HEIGHT = 1080;

        geese = new Array<>();
        worldObjects = new Array<>();
        inventory = new Inventory(1);
        player = new Player(0.1f, geese, worldObjects, inventory, null);
        player.setCentreX(500);
        player.setCentreY(500);
        megaphone = new Megaphone(500, 500, player, geese, inventory);
        inventory.addItem(megaphone, 1);
    }

    // Spawn a goose at x, y and add it to the geese
    private Goose spawnGooseAt(float x, float y) {
        Goose goose = new Goose(1f, player, geese, worldObjects, inventory, null);
        goose.setCentreX(x);
        goose.setCentreY(y);
        geese.add(goose);
        return goose;
    }

    // Build the entity table the megaphone uses to find nearby geese
    private void buildEntityTable() {
        GameScreen.entityTable = new EntityTable(player, geese, new Array<>());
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

    // --- TEST FAILS (not out fault) --- only fails run on its own with updated code, shrinking RADIUS hides it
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
