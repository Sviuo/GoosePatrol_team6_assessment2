// No Tests Fail 20/12/26

package io.github.gooseGame.Entities;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.mockito.Mockito.mock;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GooseTest {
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
        player = new Player(100, 100, 0.1f, 1000, 1000, null, playerIdle, playerToward, playerAway, playerLeft, playerRight);
    }

    // Spawn a new goose at x and y
    private Goose newGooseAt(float x, float y) {
        return new Goose(x, y, 1f, 1000, 1000, player, gooseToward, gooseAway, gooseLeft, gooseRight);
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
        double startDistance = goose.distanceFrom(player);
        goose.update(0.1f);
        double endDistance = goose.distanceFrom(player);
        assertTrue(endDistance < startDistance, "unscared goose after 0.1s is closer to player");
    }

    // Test goose moves away from player
    @Test
    void scaredGooseMovesAwayFromPlayer() {
        Goose goose = newGooseAt(500, 500);
        goose.update(0.01f);
        goose.scare(2.25f);
        double startDistance = goose.distanceFrom(player);
        goose.update(0.1f);
        double endDistance = goose.distanceFrom(player);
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
        double distance = goose.distanceFrom(player);
        assertEquals(5.0, distance, 0.001, "goose 3 right and 4 up from player is distance 5"); //3,4,5 triangle :)
    }

    // Test if goose is same position as player they share coords
    @Test
    void distanceFromPlayerIsZeroAtSamePosition() {
        Goose goose = newGooseAt(100, 100);
        double distance = goose.distanceFrom(player);
        assertEquals(0.0, distance, 0.001, "when goose at player's position, distance = 0");
    }
}
