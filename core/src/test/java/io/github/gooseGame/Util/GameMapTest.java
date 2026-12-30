// No test fail 20/12/26

package io.github.gooseGame.Util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.Mockito.mock;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.WorldObjects.Collider;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Util.GameMap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GameMapTest {
    private static Texture playerIdle;
    private static Texture playerToward;
    private static Texture playerAway;
    private static Texture playerLeft;
    private static Texture playerRight;
    private GameMap gameMap;

    @BeforeAll
    static void setUpGdx() {
        new HeadlessApplication(new ApplicationAdapter() {});
        Gdx.gl = mock(GL20.class);
        Gdx.gl20 = Gdx.gl;
        playerIdle = new Texture("Entities/player_idle.png");
        playerToward = new Texture("Entities/player_towards.png");
        playerAway = new Texture("Entities/player_away.png");
        playerLeft = new Texture("Entities/player_walk_left.png");
        playerRight = new Texture("Entities/player_walk_right.png");
    }

    @BeforeEach
    void setUp() {
        TiledMap map = new TiledMap();
        TiledMapTileLayer water = newLayer("Water");
        for (int x = 0; x < 10; ++x) {
            for (int y = 0; y < 20; ++y) {
                water.setCell(x, y, new TiledMapTileLayer.Cell());
            }
        }
        map.getLayers().add(water);
        map.getLayers().add(newLayer("Rocks"));
        map.getLayers().add(newLayer("Trees"));
        map.getLayers().add(newLayer("Buildings"));
        gameMap = new GameMap(map);
    }

    private TiledMapTileLayer newLayer(String name) {
        TiledMapTileLayer layer = new TiledMapTileLayer(20, 20, 5, 5);
        layer.setName(name);
        return layer;
    }

    // Spawn a collider at x, y with the given radius
    private Collider newColliderAt(float x, float radius) { // inline y for the moment as JetBrains likes it
        return new Collider(x, (float) 50, radius);
    }

    // Test entity fully inside the water is fully in water
    @Test
    void waterPropertyAppliesAbsoluteWhenFullyInWater() {
        Collider entity = newColliderAt(20, 3);
        assertTrue(gameMap.layerAppliesAbsolute(entity, "water"), "entity well inside water is fully in water");
    }

    // Test entity half on the shore isn't fully in water
    @Test
    void waterPropertyAppliesAbsoluteFalseWhenPartlyInWater() {
        Collider entity = newColliderAt(50, 10);
        assertFalse(gameMap.layerAppliesAbsolute(entity, "water"), "entity across the water edge is not fully in water");
    }

    // Test entity half on the shore is touching water
    @Test
    void waterPropertyAppliesWhenPartlyInWater() {
        Collider entity = newColliderAt(50, 10);
        assertTrue(gameMap.layerApplies(entity, "water"), "entity across the water edge is touching water");
    }

    // Test entity on dry land isn't touching water
    @Test
    void waterPropertyAppliesFalseOnDryLand() {
        Collider entity = newColliderAt(80, 3);
        assertFalse(gameMap.layerApplies(entity, "water"), "entity well inside dry land is not touching water");
    }

    // Test asking for a property the map doesn't know/have throws an error
    @Test
    void rejectsUnknownProperty() {
        assertThrows(IllegalArgumentException.class, () -> gameMap.hasLayer("lava", 0, 0), "property lava doesn't exist. IllegalArgumentException");
    }

    // Test only the edge tiles of the water get colliders
    @Test
    void tileCollidersOnlyOnEdgeTiles() {
        Array<Vector2> edges = gameMap.getEdgePositions("water");
        assertEquals(56, edges.size, "10 x 20 water block has correct 56 edge tiles");
    }

    // helper to load map from game. Only used twice so not essential but correct
    private void loadRealMap() {
        TiledMap realMap = new TmxMapLoader().load("Tiled/Campus.tmx");
        gameMap = new GameMap(realMap);
    }

    // Test real map is 1920 wide, same as background image
    @Test
    void realMapWidthIs1920() {
        loadRealMap();
        float mapWidth = gameMap.getWorldWidth();
        assertEquals(1920f, mapWidth, 0.001f, "real map is 1920 wide");
    }


    // Test player spawn in the middle of the map isn't touching a building
    @Test
    void playerSpawnCentreNotInBuilding() {
        loadRealMap();
        Player spawnedPlayer = new Player(970, 575, 1.2f, 1920, 1080, null, playerIdle, playerToward, playerAway, playerLeft, playerRight);
        assertFalse(gameMap.layerApplies(spawnedPlayer, "buildings"), "player spawned at 970, 575 is not touching building");
    }
}
