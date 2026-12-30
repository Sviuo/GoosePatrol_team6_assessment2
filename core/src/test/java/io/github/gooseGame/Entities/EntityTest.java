// No Tests Fail 20/12/26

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
import io.github.goosegame.WorldObjects.Collider;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.WorldObjects.Rock;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class EntityTest {
    private static Texture gooseToward;
    private static Texture gooseAway;
    private static Texture gooseLeft;
    private static Texture gooseRight;
    private static Texture rockBob;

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
        rockBob = new Texture("WorldObjects/rock_bob.png");
    }

    private Collider newColliderAt(float x) { // inline y for now
        return new Collider(x, (float) 100, 10f);
    }

    // goose is radius 10 at scale 1 so works as the entity for clamp tests
    private Goose newGooseAt(float x, float y) {
        return new Goose(x, y, 1f, 1000, 1000, null, gooseToward, gooseAway, gooseLeft, gooseRight);
    }

    // Overlap Tests

    // Test two entities on top of each other overlap
    @Test
    void entityOverlapsOverlappingEntity() {
        Collider first = newColliderAt(100);
        Collider second = newColliderAt(110);
        assertTrue(first.overlaps(second), "entities with radius 10 that are 10 apart overlap");
    }

    // Test two entities apart don't overlap
    @Test
    void entityDoesNotOverlapEntityFarAway() {
        Collider first = newColliderAt(100);
        Collider second = newColliderAt(130);
        assertFalse(first.overlaps(second), "entities with radius 10 that are 30 apart has no overlap");
    }

    // Test an entity doesn't count as overlapping itself
    @Test
    void entityDoesNotOverlapItself() {
        Collider entity = newColliderAt(100);
        assertFalse(entity.overlaps(entity), "entity checked against itself does not overlap");
    }

    // Test entity overlaps a rock it is touching
    @Test
    void entityOverlapsOverlappingWorldObject() {
        Collider entity = newColliderAt(100);
        Rock rock = new Rock(1f, rockBob);
        rock.setCentreX(110);
        rock.setCentreY(100);
        assertTrue(entity.overlaps(rock), "radius 10 entity 10 from radius 14 rock overlap");
    }

    // Test entity never overlaps something that isn't in the game world
    @Test
    void entityDoesNotOverlapNonGameObject() {
        Collider entity = newColliderAt(100);
        assertFalse(entity.overlaps(null), "entity checked against nothing does not overlap");
    }

    // World Boundary Tets

    // Test entity with location past the left edge is pulled back inside
    @Test
    void clampToWorldPullsEntityBackFromLeftEdge() {
        Goose entity = newGooseAt(-50, 500);
        entity.clampToWorld(1000, 1000);
        assertEquals(10f, entity.getCentreX(), 0.001f, "radius 10 entity at x -50 clamped to x 10");
    }

    // Test entity with location past the right edge is pulled back inside
    @Test
    void clampToWorldPullsEntityBackFromRightEdge() {
        Goose entity = newGooseAt(1050, 500);
        entity.clampToWorld(1000, 1000);
        assertEquals(990f, entity.getCentreX(), 0.001f, "radius 10 entity at x 1050 and world 1000 wide entity clamped to x 990");
    }

    // Test entity with location past the top edge is pulled back inside
    @Test
    void clampToWorldPullsEntityBackFromTopEdge() {
        Goose entity = newGooseAt(500, 1050);
        entity.clampToWorld(1000, 1000);
        assertEquals(990f, entity.getCentreY(), 0.001f, "radius 10 entity at y 1050 and world 1000 high entity clamped to y 990");
    }

    // Test entity already inside the world border isn't moved
    @Test
    void clampToWorldLeavesEntityInsideAlone() {
        Goose entity = newGooseAt(500, 500);
        entity.clampToWorld(1000, 1000);
        assertEquals(500f, entity.getCentreX(), 0.001f, "entity at x 500 inside world stays at x 500");
    }
}
