package io.github.goosegame.Items;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Util.Body;
import io.github.goosegame.Util.GameMap;
import io.github.goosegame.Util.ObjectOperations;
import io.github.goosegame.Util.ObjectTable;
import io.github.goosegame.WorldObjects.Collider;
import io.github.goosegame.WorldObjects.WorldObject;

/**
 * Owns and updates all active MapPickups for a single screen.
 * Keep as an instance field on GameScreen so uncollected positions and removals
 * persist across temporary screen switches.
 */
public class PickupManager {
    private static final int MAX_SPAWN_ATTEMPTS = 50;

    private final Array<MapPickup> pickups = new Array<>();
    private final Array<Body> nearbyScratch = new Array<>();

    /**
     * Adds an already-positioned pickup to the map.
     */
    public void add(MapPickup pickup) {
        if (pickup != null && !pickup.isCollected()) {
            pickups.add(pickup);
        }
    }

    /**
     * Creates and registers a pickup at explicit world coordinates.
     */
    public MapPickup addAt(float x, float y, float pickupRadius, float drawSize, int amount, Item item) {
        MapPickup pickup = new MapPickup(x, y, pickupRadius, drawSize, amount, item);
        pickups.add(pickup);
        return pickup;
    }

    /**
     * Places a pickup at a random valid location clear of buildings, collidable world objects,
     * and the player's pickup reach. Returns null if no clear spot is found.
     */
    public MapPickup spawnRandom(float pickupRadius, float drawSize, int amount, Item item, GameMap gameMap, ObjectTable objectTable, Player player) {
        float worldWidth = gameMap.getWorldWidth();
        float worldHeight = gameMap.getWorldHeight();
        float clearanceRadius = drawSize / 2f;

        if (worldWidth <= drawSize || worldHeight <= drawSize) {
            return null;
        }

        // Probe uses the sprite footprint rather than the larger pickup aura so narrow paths still work
        Collider probe = new Collider(0f, 0f, clearanceRadius);
        boolean checkBuildings = gameMap.hasLayer("buildings");
        boolean checkWater = gameMap.hasLayer("water");

        for (int attempt = 0; attempt < MAX_SPAWN_ATTEMPTS; ++attempt) {
            float x = MathUtils.random(clearanceRadius, worldWidth - clearanceRadius);
            float y = MathUtils.random(clearanceRadius, worldHeight - clearanceRadius);
            probe.setCentreX(x);
            probe.setCentreY(y);

            if (checkBuildings && gameMap.layerApplies(probe, "buildings")) continue;
            if (checkWater && gameMap.layerApplies(probe, "water")) continue;

            if (player != null) {
                float minPlayerDist = pickupRadius + player.getHitbox_radius();
                if (Vector2.dst2(x, y, player.getCentreX(), player.getCentreY()) < minPlayerDist * minPlayerDist) {
                    continue;
                }
            }

            boolean overlapsPickup = false;
            for (int i = 0; i < pickups.size; ++i) {
                if (probe.overlaps(pickups.get(i))) {
                    overlapsPickup = true;
                    break;
                }
            }
            if (overlapsPickup) continue;


            boolean blocked = false;
            if (objectTable != null) {
                objectTable.getNearby(probe, nearbyScratch);
                for (int i = 0; i < nearbyScratch.size; ++i) {
                    Body other = nearbyScratch.get(i);
                    if (other instanceof WorldObject obj && obj.isCollidable() && probe.overlaps(obj)) {
                        blocked = true;
                        break;
                    }
                }
            }
            if (blocked) continue;

            return addAt(x, y, pickupRadius, drawSize, amount, item);
        }

        return null;
    }

    /**
     * Animates pickups, attempts collection into inventory, and removes fully collected entries.
     */
    public void update(float delta, Player player, Inventory inventory) {
        for (int i = pickups.size - 1; i >= 0; --i) {
            MapPickup pickup = pickups.get(i);
            pickup.update(delta);
            if (pickup.tryCollect(player, inventory)) {
                pickups.removeIndex(i);
            }
        }
    }

    public void draw(SpriteBatch batch, OrthographicCamera camera) {
        for (int i = 0; i < pickups.size; ++i) {
            MapPickup pickup = pickups.get(i);
            if (!ObjectOperations.isOffScreen(pickup, camera)) {
                pickup.draw(batch);
            }
        }
    }

    public void drawHitboxes(ShapeRenderer shapeRenderer, OrthographicCamera camera) {
        for (int i = 0; i < pickups.size; ++i) {
            MapPickup pickup = pickups.get(i);
            if (!ObjectOperations.isOffScreen(pickup, camera)) {
                pickup.drawHitbox(shapeRenderer);
            }
        }
    }

    public Array<MapPickup> getPickups() {
        return pickups;
    }

    public int getCount() {
        return pickups.size;
    }

    public void clear() {
        pickups.clear();
    }
}
