package io.github.goosegame.Items;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Main;
import io.github.goosegame.Notifications_Achievements.NotificationManager;
import io.github.goosegame.Notifications_Achievements.WarningNotification;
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
    private String pickupWarning;

    private static final int MAX_SPAWN_ATTEMPTS = 50;

    private final NotificationManager warningNotifications = new NotificationManager();
    private final Array<MapPickup> pickups = new Array<>();
    private final Array<Body> nearbyScratch = new Array<>();

    /**
     * Adds an existing pickup item to map
     * @param pickup the pickup that gets added
     */
    public void add(MapPickup pickup) {
        if (pickup != null && !pickup.isCollected()) {
            pickups.add(pickup);
        }
    }

    /**
     * Creates a new pickup item at co-ords and adds it to pickups array
     * @param x pos x spawn
     * @param y pos y spawn
     * @param pickupRadius hitbox for the map pickup - used for collision detection
     * @param drawSize how big the icon ison the map
     * @param amount how many of the item are rewarded on pickup
     * @param item  The map pickup item
     * @return the new pickup item
     */
    public MapPickup addAt(float x, float y, float pickupRadius, float drawSize, int amount, Item item) {
        MapPickup pickup = new MapPickup(x, y, pickupRadius, drawSize, amount, item);
        pickups.add(pickup);
        return pickup;
    }

    /**
     * Spawns pickup item at a random valid location on the map
     * @param pickupRadius hitbox for the map pickup - used for collision detection
     * @param drawSize how big the icon ison the map
     * @param amount how many of the item are rewarded on pickup
     * @param item The map pickup item
     * @param gameMap the map the item is on
     * @param objectTable the table associated with the map - used to test valid spawn location
     * @param player the player who will be picking it up
     * @return null if wasn't spawned / The pickup item if it was spawned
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
     * Updates all pickup items and trys to pick them up
     * @param delta time since last render call
     * @param player the player trying tp pick it up
     * @param inventory the inventory that the item will go to on successful pickup
     */
    public void update(float delta, Player player, Inventory inventory, Main game) {
        for (int i = pickups.size - 1; i >= 0; --i) {
            MapPickup pickup = pickups.get(i);
            pickup.update(delta);

            // Attempts pickup - if inventory full pickup stays and warningNotif is sent
            if (pickup.getCooldown() <= 0 && pickup.tryCollect(player, inventory)) {
                if (pickup.isCollected())
                    pickups.removeIndex(i);
                else if (!pickup.justPickedUp())
                    addWarningNotif(warningNotifications, game, pickup);
            }
        }
    }

    /**
     * Calls draw on the map pickup items
     * @param batch current draw batch
     * @param camera current camera
     */
    public void draw(SpriteBatch batch, OrthographicCamera camera) {
        for (int i = 0; i < pickups.size; ++i) {
            MapPickup pickup = pickups.get(i);
            if (!ObjectOperations.isOffScreen(pickup, camera)) {
                pickup.draw(batch);
            }
        }
    }


    public void drawNotifications(float delta, SpriteBatch batch) {
        warningNotifications.draw(delta, batch);
    }

    /**
     * Draws hitboxes for the pickup radius
     * @param shapeRenderer current shape renderer batch
     * @param camera current camera
     */
    public void drawHitboxes(ShapeRenderer shapeRenderer, OrthographicCamera camera) {
        for (int i = 0; i < pickups.size; ++i) {
            MapPickup pickup = pickups.get(i);
            if (!ObjectOperations.isOffScreen(pickup, camera)) {
                pickup.drawHitbox(shapeRenderer);
            }
        }
    }


    /**
     * Creates a warning notification when a players inventory is full and they
     * walk close enough to a pickup that pickup is attempted
     */
    public void addWarningNotif(NotificationManager manager, Main game, MapPickup pickup) {
        if (manager == null) return;

        pickupWarning = "Max Amount: "  + pickup.getItem().getMAX_AMOUNT() + " Reached";
        // to be implemented
        manager.queue(new WarningNotification(pickupWarning, 1.5f, 2.5f, game));
    }

//    /**
//     * Adds a GeneralNotification to a given NotificationManager
//     */
//    public void addPickupNotif(NotificationManager manager) {
//        if (manager == null) return;
//
//        // to be implemented
//        manager.queue(new GeneralNotification());
//    }

    /**
     * @return array of all map pickups
     */
    public Array<MapPickup> getPickups() {
        return pickups;
    }

    /**
     * @return number of map pickups currently available
     */
    public int getCount() {
        return pickups.size;
    }

    /**
     * Clears all map pickups
     */
    public void clear() {
        pickups.clear();
    }
}
