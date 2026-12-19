// No Tests Fail as of where team 9 left it

package io.github.gooseGame.Util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.Mockito.mock;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.Collider;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Util.ObjectOperations;
import io.github.goosegame.WorldObjects.Rock;
import io.github.goosegame.WorldObjects.WorldObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ObjectOperationsTest {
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
        geese = new Array<>();
        worldObjects = new Array<>();
    }

    private Collider newColliderAt(float x) { // Inline y as 100 for now but if any goose spawns away from that will need a y float
        return new Collider(x, (float) 100, 10f, null, geese, worldObjects, null, null);
    }

    // Test overlapping entity is pushed away by half of the overlap
    @Test
    void separatePushesOverlappingEntityAway() {
        Collider target = newColliderAt(100);
        Collider actor = newColliderAt(110);
        ObjectOperations.separate(target, actor, 1f);
        assertEquals(95f, target.getCentreX(), 0.001f, "overlap 10, force 1 results in target pushed 5 left to x 95");
    }

    // Test entity just touching is not moved
    @Test
    void separateDoesNotMoveEntityThatIsJustTouching() {
        Collider target = newColliderAt(100);
        Collider actor = newColliderAt(120);
        ObjectOperations.separate(target, actor, 1f);
        assertEquals(100f, target.getCentreX(), 0.001f, "distance 20 equals rad 10+10 so target stays at x 100");
    }

    // Test entity far away is not moved
    @Test
    void separateDoesNotMoveEntityThatIsFarAway() {
        Collider target = newColliderAt(100);
        Collider actor = newColliderAt(130);
        ObjectOperations.separate(target, actor, 1f);
        assertEquals(100f, target.getCentreX(), 0.001f, "distance 30, rad 10+10 so target stays at x 100");
    }

    // Test entity on the exact same position is not moved
    @Test
    void separateDoesNotMoveEntityAtSamePosition() {
        Collider target = newColliderAt(100);
        Collider actor = newColliderAt(100);
        ObjectOperations.separate(target, actor, 1f);
        assertEquals(100f, target.getCentreX(), 0.001f, "distance 0 so target stays at x 100");
    }

    // Test entity is pushed away from a rock
    @Test
    void separatePushesEntityAwayFromWorldObject() {
        Collider target = newColliderAt(100);
        Rock rock = new Rock(1f);
        rock.setCentreX(110);
        rock.setCentreY(100);
        ObjectOperations.separate(target, rock, 1f);
        assertEquals(93f, target.getCentreX(), 0.001f, "overlap 14 with rock, force 1 results in target pushed 7 left to x 93");
    }

    // Test separating from something that isn't an entity or world object throws an error
    @Test
    void separateRejectsObjectThatIsNotEntityOrWorldObject() {
        Collider target = newColliderAt(100);
        String notAGameObject = "rock";
        assertThrows(IllegalArgumentException.class, () -> ObjectOperations.separate(target, notAGameObject, 1f), "separate from a String. IllegalArgumentException");
    }
}
