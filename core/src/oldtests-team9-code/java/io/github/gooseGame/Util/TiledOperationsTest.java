// 1 test fail as of where team 9 left it, playerSpawnNotInBuilding not our fault
// Tets fail checked on Tyrnan's Linux Machine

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
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.Collider;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Util.TiledOperations;
import io.github.goosegame.WorldObjects.WorldObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TiledOperationsTest {
    private Array<Goose> geese;
    private Array<WorldObject> worldObjects;

    @BeforeAll
    static void setUpGdx() {
        new HeadlessApplication(new ApplicationAdapter() {});
        Gdx.gl = mock(GL20.class);
        Gdx.gl20 = Gdx.gl;
    }

    @BeforeEach
    void setUp() {
        geese = new Array<>();
        worldObjects = new Array<>();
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
        TiledOperations.initialise(map, null, geese, worldObjects);
    }

    private TiledMapTileLayer newLayer(String name) {
        TiledMapTileLayer layer = new TiledMapTileLayer(20, 20, 5, 5);
        layer.setName(name);
        return layer;
    }

    // Spawn a collider at x, y with the given radius
    private Collider newColliderAt(float x, float radius) { // inline y for the moment as JetBrains likes it
        return new Collider(x, (float) 50, radius, null, geese, worldObjects);
    }

    // Test entity fully inside the water is fully in water
    @Test
    void waterPropertyAppliesAbsoluteWhenFullyInWater() {
        Collider entity = newColliderAt(20, 3);
        assertTrue(TiledOperations.propertyAppliesAbsolute(entity, "water"), "entity well inside water is fully in water");
    }

    // Test entity half on the shore isn't fully in water
    @Test
    void waterPropertyAppliesAbsoluteFalseWhenPartlyInWater() {
        Collider entity = newColliderAt(50, 10);
        assertFalse(TiledOperations.propertyAppliesAbsolute(entity, "water"), "entity across the water edge is not fully in water");
    }

    // Test entity half on the shore is touching water
    @Test
    void waterPropertyAppliesWhenPartlyInWater() {
        Collider entity = newColliderAt(50, 10);
        assertTrue(TiledOperations.propertyApplies(entity, "water"), "entity across the water edge is touching water");
    }

    // Test entity on dry land isn't touching water
    @Test
    void waterPropertyAppliesFalseOnDryLand() {
        Collider entity = newColliderAt(80, 3);
        assertFalse(TiledOperations.propertyApplies(entity, "water"), "entity well inside dry land is not touching water");
    }

    // Test asking for a property the map doesn't know/have throws an error
    @Test
    void rejectsUnknownProperty() {
        assertThrows(IllegalArgumentException.class, () -> TiledOperations.hasProperty("lava", 0, 0), "property lava doesn't exist. IllegalArgumentException");
    }

    // Test only the edge tiles of the water get colliders
    @Test
    void tileCollidersOnlyOnEdgeTiles() {
        Array<Collider> colliders = TiledOperations.tileColliders("water");
        assertEquals(56, colliders.size, "10 x 20 water block has correct 56 edge colliders");
    }

    // helper to load map from game. Only used twice so not essential but correct
    private void loadRealMap() {
        TiledMap realMap = new TmxMapLoader().load("Tiled/Campus.tmx");
        TiledOperations.initialise(realMap, null, geese, worldObjects);
    }

    // Test real map is 1920 wide, same as background image
    @Test
    void realMapWidthIs1920() {
        loadRealMap();
        float mapWidth = TiledOperations.layer_w * TiledOperations.tile_w;
        assertEquals(1920f, mapWidth, 0.001f, "real map is 1920 wide");
    }


    // Tets currently fails (not out fault)
    // Test player spawn in the middle of the map isn't touching a building
    @Test
    void playerSpawnCentreNotInBuilding() {
        loadRealMap();
        Player spawnedPlayer = new Player(null, 960, 540, 0.03f, geese, worldObjects, new Array<>(), new Array<>());
        assertFalse(TiledOperations.propertyApplies(spawnedPlayer, "building"), "player spawned at 960, 540 is not touching building");
    }
}
