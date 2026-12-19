// No tests fail as of where team 9 left it

package io.github.gooseGame.Entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.Mockito.mock;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.Entity;
import io.github.goosegame.Entities.EntityTable;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Util.TiledOperations;
import io.github.goosegame.WorldObjects.WorldObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class EntityTableTest {
    private Player player;
    private Array<Goose> geese;
    private Array<WorldObject> worldObjects;
    private Array<Entity> found;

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

        geese = new Array<>();
        worldObjects = new Array<>();
        player = new Player(1.2f, geese, worldObjects, null, null);
        player.setCentreX(500);
        player.setCentreY(500);
        found = new Array<>();
    }

    // Spawn a goose at given x and y and add it to geese
    private Goose spawnGooseAt(float x, float y) {
        Goose goose = new Goose(1f, player, geese, worldObjects, null, null);
        goose.setCentreX(x);
        goose.setCentreY(y);
        geese.add(goose);
        return goose;
    }

    // Build a new table with no map colliders
    private EntityTable newTable() {
        return new EntityTable(player, geese, new Array<>());
    }

    // Test that goose near to player is actually nearby
    @Test
    void getNearbyFindsGooseNextToPlayer() {
        Goose goose = spawnGooseAt(515, 500);
        EntityTable table = newTable();
        table.getNearby(player, found);
        assertTrue(found.contains(goose, true), "goose 15 from player, hitboxes 8.4 + 10 overlap, goose is found nearby");
    }

    // Test a goose spawned across the map is not found as nearby by the getNearby function
    @Test
    void getNearbyIgnoresFarGoose() {
        Goose goose = spawnGooseAt(1500, 900);
        EntityTable table = newTable();
        table.getNearby(player, found);
        assertFalse(found.contains(goose, true), "goose 1000+ from player is not found nearby");
    }

    // Test getEntities function works on geese (goose location lookup = goose actual location)
    @Test
    void getEntitiesAtWorksOnGeese() {
        Goose goose = spawnGooseAt(802, 802);
        EntityTable table = newTable();
        table.getEntitiesAt(802, 802, found);
        assertTrue(found.contains(goose, true), "goose at 802, 802 and is found at 802, 802");
    }

    // Test nothing is found in the entity table (nothing has coordinates) outside the map boundaries
    @Test
    void getEntitiesAtOffMapFindsNothing() {
        spawnGooseAt(802, 802);
        EntityTable table = newTable();
        table.getEntitiesAt(-10, -10, found);
        assertEquals(0, found.size, "position -10, -10 is off the map and nothing found");
    }

    // Test that goose is correctly found at new spot once moved and table rebuilt
    @Test
    void rebuildTableFindsGooseAtNewPosition() {
        Goose goose = spawnGooseAt(102, 102);
        EntityTable table = newTable();
        goose.setCentreX(802);
        goose.setCentreY(802);
        table.rebuild(player, geese);
        table.getEntitiesAt(802, 802, found);
        assertTrue(found.contains(goose, true), "goose moved to 802, 802 then rebuilt and correctly found at 802, 802");
    }
}
