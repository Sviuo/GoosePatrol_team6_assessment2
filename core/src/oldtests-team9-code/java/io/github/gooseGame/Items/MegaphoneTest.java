// 1 test fails megaphoneDoesNotScareGooseJustOutsideRadiusDiagonally as of where team 9 left it
// not our fault, Test fail checked on Tyrnan's Linux Machine

package io.github.gooseGame.Items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.EntityTable;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Items.InventorySlot;
import io.github.goosegame.Items.Megaphone;
import io.github.goosegame.Screens.GameScreen;
import io.github.goosegame.Util.TiledOperations;
import io.github.goosegame.WorldObjects.WorldObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MegaphoneTest {
    private Player player;
    private Array<Goose> geese;
    private Array<WorldObject> worldObjects;
    private InventorySlot slot;
    private Megaphone megaphone;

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
        player = new Player(null, 500, 500, 0.1f, geese, worldObjects, new Array<>(), new Array<>());
        megaphone = new Megaphone(null, 500, 500, player, geese);
        slot = new InventorySlot(1);
        slot.setItem(megaphone);
        megaphone.setInventorySlot(slot);
    }

    // Spawn a goose at x, y and add it to the geese
    private Goose spawnGooseAt(float x, float y) {
        Goose goose = new Goose(null, x, y, 1f, player, geese, worldObjects);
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

    // Test using the megaphone takes it out of the inventory slot
    @Test
    void useItemEmptiesInventorySlot() {
        megaphone.useItem();
        assertNull(slot.getItem(), "megaphone used, slot previously occupied is now empty");
    }

    // Test goose close to the megaphone gets scared
    @Test
    void megaphoneScaresGooseInsideRadius() {
        Goose goose = spawnGooseAt(550, 500);
        buildEntityTable();
        megaphone.useItem();
        megaphone.update(0.1f);
        assertTrue(goose.isScared(), "goose 50 from megaphone, radius 125, goose scared");
    }

    // Test goose far from the megaphone is not scared
    @Test
    void megaphoneDoesNotScareGooseFarAway() {
        Goose goose = spawnGooseAt(900, 500);
        buildEntityTable();
        megaphone.useItem();
        megaphone.update(0.1f);
        assertFalse(goose.isScared(), "goose 400 from megaphone, radius 125, goose not scared");
    }

    // --- TEST FAILS (not out fault) ---
    // Test goose just outside the radius on a diagonal is not scared
    @Test
    void megaphoneDoesNotScareGooseJustOutsideRadiusDiagonally() {
        Goose goose = spawnGooseAt(600, 600);
        buildEntityTable();
        megaphone.useItem();
        megaphone.update(0.1f);
        assertFalse(goose.isScared(), "goose 141 from megaphone on diagonal, radius 125. goose not scared");
    }

    // Test megaphone is still placed just before its 2 seconds time run out
    @Test
    void megaphoneStillPlacedJustBeforeTwoSeconds() {
        buildEntityTable();
        megaphone.useItem();
        megaphone.update(1.9f);
        megaphone.update(0.01f);
        assertEquals(2, megaphone.getState(), "megaphone placed, 1.91s (1.9+0.01) passed, mp still placed (correct state, 2)");
    }

    // Test megaphone is used up just after its 2 seconds run out
    @Test
    void megaphoneUsedUpJustAfterTwoSeconds() {
        buildEntityTable();
        megaphone.useItem();
        megaphone.update(2.1f);
        megaphone.update(0.01f);
        assertEquals(-1, megaphone.getState(), "megaphone placed, 2.11s passed, used up (correct state, -1)");
    }
}
