// No Tests Fail as of where team 9 left it

package io.github.gooseGame.Entities;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.mockito.Mockito.mock;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Screens.GameScreen;
import io.github.goosegame.WorldObjects.WorldObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GooseTest {
    private Player player;
    private Array<Goose> geese;
    private Array<WorldObject> worldObjects;

    // no graphics in headless so stub GL otherwise textures crash
    @BeforeAll
    static void setUpGdx() {
        new HeadlessApplication(new ApplicationAdapter() {});
        Gdx.gl = mock(GL20.class);
        Gdx.gl20 = Gdx.gl;
    }

    @BeforeEach
    void setUp() {
        GameScreen.WORLD_WIDTH = 1000;
        GameScreen.WORLD_HEIGHT = 1000;
        geese = new Array<>();
        worldObjects = new Array<>();
        player = new Player(0.1f, geese, worldObjects, null, null);
        player.setCentreX(100);
        player.setCentreY(100);
    }

    // Spawn a new goose at x and y
    private Goose newGooseAt(float x, float y) {
        Goose goose = new Goose(1f, player, geese, worldObjects, null, null);
        goose.setCentreX(x);
        goose.setCentreY(y);
        return goose;
    }

    // test scared goose is scared
    @Test
    void scaredGooseIsScared() {
        Goose goose = newGooseAt(500, 500);
        goose.scare(2.25f);
        assertTrue(goose.isScared(), "goose scared for 2.25s still scared scared");
    }

    // Test goose is still scared just before the scare ends
    @Test
    void gooseStillScaredJustBeforeScareEnds() {
        Goose goose = newGooseAt(500, 500);
        goose.scare(2.25f);
        goose.update(2.24f);
        assertTrue(goose.isScared(), "goose scared for 2.25s, 2.24s passed and is still scared");
    }

    // Test a goose is not scared just after the scare ends
    @Test
    void gooseNotScaredJustAfterScareEnds() {
        // Given a goose scared for 2.25 seconds
        Goose goose = newGooseAt(500, 500);
        goose.scare(2.25f);
        goose.update(2.24f);
        goose.update(0.02f);
        assertFalse(goose.isScared(), "goose scared for 2.25s, 2.26s passed and is not scared");
    }

    // Check that a scare if duration zero does not scare the goose
    @Test
    void zeroScareDurationDoesNotScare() {
        Goose goose = newGooseAt(500, 500);
        goose.scare(0f);
        assertFalse(goose.isScared(), "goose scared for 0s is not scared");
    }

    // tests a somehow negative scare duration does not scare
    @Test
    void negativeScareDurationDoesNotScare() {
        Goose goose = newGooseAt(500, 500);
        goose.scare(-1f);
        assertFalse(goose.isScared(), "goose scared for -1s -> not scared");
    }

    // Make sure goose heads in player direction
    @Test
    void gooseMovesTowardsPlayer() {
        Goose goose = newGooseAt(500, 500);
        double startDistance = goose.distanceFromPlayer(player);
        goose.update(0.1f);
        double endDistance = goose.distanceFromPlayer(player);
        assertTrue(endDistance < startDistance, "unscared goose after 0.1s is closer to player");
    }

    // Test goose moves away from player
    @Test
    void scaredGooseMovesAwayFromPlayer() {
        Goose goose = newGooseAt(500, 500);
        goose.update(0.01f);
        goose.scare(2.25f);
        double startDistance = goose.distanceFromPlayer(player);
        goose.update(0.1f);
        double endDistance = goose.distanceFromPlayer(player);
        assertTrue(endDistance > startDistance, "scared goose after 0.1s is further from player");
    }

    // Test that the goose cannot leave make boundary
    @Test
    void scaredGooseCannotLeaveWorld() {
        Goose goose = newGooseAt(20, 100);
        goose.update(0.01f);
        goose.scare(2.25f);
        goose.update(1f);
        assertEquals(15f, goose.getCentreX(), 0.001f, "scared goose running left past edge, x clamped to half its sprite width 15");
    }

    // Test goose is straight line from player
    @Test
    void distanceFromPlayerIsStraightLine() {
        Goose goose = newGooseAt(103, 104);
        double distance = goose.distanceFromPlayer(player);
        assertEquals(5.0, distance, 0.001, "goose 3 right and 4 up from player is distance 5"); //3,4,5 triangle :)
    }

    // Test if goose is same position as player they share coords
    @Test
    void distanceFromPlayerIsZeroAtSamePosition() {
        Goose goose = newGooseAt(100, 100);
        double distance = goose.distanceFromPlayer(player);
        assertEquals(0.0, distance, 0.001, "when goose at player's position, distance = 0");
    }
}
