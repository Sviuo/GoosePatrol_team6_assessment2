// No Test Fail as of where team 9 left it

package io.github.gooseGame.Items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.EntityTable;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Items.InventorySlot;
import io.github.goosegame.Items.Seeds;
import io.github.goosegame.Screens.GameScreen;
import io.github.goosegame.Util.TiledOperations;
import io.github.goosegame.WorldObjects.WorldObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SeedsTest {
    private Player player;
    private Array<Goose> geese;
    private Array<WorldObject> worldObjects;
    private Seeds seeds;

    // no graphics in headless so stub GL otherwise font plus textures crash
    @BeforeAll
    static void setUpGdx() {
        new HeadlessApplication(new ApplicationAdapter() {});
        Gdx.gl = mock(GL20.class);
        Gdx.gl20 = Gdx.gl;
    }

    @BeforeEach
    void setUp() {
        TiledOperations.tile_w = 5;
        TiledOperations.tile_h = 5;
        TiledOperations.layer_w = 384;
        TiledOperations.layer_h = 216;
        GameScreen.WORLD_WIDTH = 1920;
        GameScreen.WORLD_HEIGHT = 1080;
        geese = new Array<>();
        worldObjects = new Array<>();
        player = new Player(null, 500, 500, 0.1f, geese, worldObjects, new Array<>(), new Array<>());
        seeds = new Seeds(null, 500, 500, player, geese);
        InventorySlot invSlot = new InventorySlot(1);
        invSlot.setItem(seeds);
        seeds.setInventorySlot(invSlot);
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
        Goose nearGoose = new Goose(null, 550, 500, 1f, player, geese, worldObjects);
        geese.add(nearGoose);
        GameScreen.entityTable = new EntityTable(player, geese, new Array<>());
        seeds.useItem();
        seeds.drawPlacedEffect(mock(ShapeRenderer.class), 0.1f);
        assertSame(seeds, nearGoose.targetedItem, "goose 50 away, radius 125, goose go for seeds");
    }

    // Test seeds still down just before 10s up
    @Test
    void seedsStillDownBefore10s() {
        seeds.useItem();
        seeds.update(9.9f);
        seeds.update(0.01f);
        assertEquals(2, seeds.getState(), "9.91s after placing, seed still placed (state 2)");
    }

    // Test seeds gone just after 10s up
    @Test
    void seedsGoneAfter10s() {
        seeds.useItem();
        seeds.update(10.1f);
        seeds.update(0.01f);
        assertEquals(-1, seeds.getState(), "10.11s after placing, seed used up (state -1)");
    }
}
