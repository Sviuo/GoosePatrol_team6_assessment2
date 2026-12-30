// No tests fail 20/12/26

package io.github.gooseGame.Entities;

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
import io.github.goosegame.Entities.*;
import io.github.goosegame.Util.Body;
import io.github.goosegame.Util.ObjectTable;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ObjectTableTest {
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
    private Array<Body> found;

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
        player = new Player(500, 500, 1.2f, 1920, 1080, null, playerIdle, playerToward, playerAway, playerLeft, playerRight);
        found = new Array<>();
    }

    // Spawn a goose at given x and y and add it to geese
    private Goose spawnGooseAt(float x, float y) {
        Goose goose = new Goose(x, y, 1f, 1920, 1080, player, gooseToward, gooseAway, gooseLeft, gooseRight);
        geese.add(goose);
        return goose;
    }

    // Build a new table with no map colliders, same grid as game (64 cells over 1920x1080)
    private ObjectTable newTable() {
        return new ObjectTable(17, 30, 64f, player, geese, new Array<>());
    }

    // Test that goose near to player is actually nearby
    @Test
    void getNearbyFindsGooseNextToPlayer() {
        Goose goose = spawnGooseAt(515, 500);
        ObjectTable table = newTable();
        table.getNearby(player, found);
        assertTrue(found.contains(goose, true), "goose 15 from player, hitboxes 8.4 + 10 overlap, goose is found nearby");
    }

    // Test a goose spawned across the map is not found as nearby by the getNearby function
    @Test
    void getNearbyIgnoresFarGoose() {
        Goose goose = spawnGooseAt(1500, 900);
        ObjectTable table = newTable();
        table.getNearby(player, found);
        assertFalse(found.contains(goose, true), "goose 1000+ from player is not found nearby");
    }

    // Test getEntities function works on geese (goose location lookup = goose actual location)
    @Test
    void getEntitiesAtWorksOnGeese() {
        Goose goose = spawnGooseAt(802, 802);
        ObjectTable table = newTable();
        table.getBodiesAt(802, 802, found);
        assertTrue(found.contains(goose, true), "goose at 802, 802 and is found at 802, 802");
    }

    // Test nothing is found in the entity table (nothing has coordinates) outside the map boundaries
    @Test
    void getEntitiesAtOffMapFindsNothing() {
        spawnGooseAt(802, 802);
        ObjectTable table = newTable();
        table.getBodiesAt(-10, -10, found);
        assertEquals(0, found.size, "position -10, -10 is off the map and nothing found");
    }

    // Test that goose is correctly found at new spot once moved and table rebuilt
    @Test
    void rebuildTableFindsGooseAtNewPosition() {
        Goose goose = spawnGooseAt(102, 102);
        ObjectTable table = newTable();
        goose.setCentreX(802);
        goose.setCentreY(802);
        table.rebuild(player, geese);
        table.getBodiesAt(802, 802, found);
        assertTrue(found.contains(goose, true), "goose moved to 802, 802 then rebuilt and correctly found at 802, 802");
    }
}
