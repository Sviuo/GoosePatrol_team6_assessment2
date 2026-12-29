package io.github.goosegame.Items;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Main;
import io.github.goosegame.Notifications_Achievements.GeneralNotification;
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
    // Max spawn attempts for each pickup - stop while loops from causing game to hang
    private static final int MAX_SPAWN_ATTEMPTS = 50;
    private final float COOLDOWN = 2.7f;                  // time before another false pickup can be attempted
    private float cooldown;

    // Notifications
    // For inventory warnings
    private String warningMessage;
    private final NotificationManager warningNotifications = new NotificationManager();
    private final float warningXPos = 0.5f;
    private final float warningYPos = 0.75f;
    // For general notifications
    private String pickupMessage;
    private final NotificationManager generalNotifications = new NotificationManager();
    private final float notifXPos = 0.5f;
    private final float notifYPos = 0.82f;

    // Arrays
    private final Array<MapPickup> pickups = new Array<>();
    private final Array<Body> nearby = new Array<>();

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

        // use collider as probe instead of normal larger pickup radius
        // so that the pickup can be placed in smaller spots that are still legal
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
                objectTable.getNearby(probe, nearby);
                for (int i = 0; i < nearby.size; ++i) {
                    Body other = nearby.get(i);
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
        if (cooldown > 0f) cooldown -= delta;

        for (int i = pickups.size - 1; i >= 0; --i) {
            MapPickup pickup = pickups.get(i);
            pickup.update(delta);

            // Attempts pickup - if inventory full pickup stays and warningNotif is sent
            if (pickup.tryCollect(player, inventory)) {
                if (pickup.isCollected()) {
                    pickups.removeIndex(i);
                    if (pickup.getAccepted() > 1) pickupMessage = "Picked up x" + pickup.getAccepted() + " " + pickup.getItem() + " Items";
                    else pickupMessage = "Picked up x" + pickup.getAccepted() + " " + pickup.getItem() + " Item";
                    addNotif(generalNotifications, game, pickup, pickupMessage);
                }
                else if (!pickup.justPickedUp() && cooldown <= 0) {
                    cooldown = COOLDOWN;
                    if (pickup.getAccepted() > 1)
                        warningMessage = "Can't pick up x" + pickup.getAccepted() + " " + pickup.getItem() + "s, Max: " + pickup.getItem().getMAX_AMOUNT();
                    else
                        warningMessage = "Can't pick up x" + pickup.getAmount() + " " + pickup.getItem() + ", Max: " + pickup.getItem().getMAX_AMOUNT();
                    addWarningNotif(warningNotifications, game, pickup, warningMessage);
                }
            }
        }
    }

    /**
     * Calls draw on the map pickup items
     * @param batch current draw batch
     * @param camera current camera
     */
    public void draw(float delta, SpriteBatch batch, OrthographicCamera camera) {
        for (int i = 0; i < pickups.size; ++i) {
            MapPickup pickup = pickups.get(i);
            if (!ObjectOperations.isOffScreen(pickup, camera)) {
                pickup.draw(delta, batch);
            }
        }

    }


    public void drawNotifications(float delta, ShapeRenderer shapeRenderer, SpriteBatch batch) {
        warningNotifications.draw(delta, shapeRenderer, batch);
        generalNotifications.draw(delta, shapeRenderer, batch);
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
     * Creates a warning notification when the player does something that may not show a visual otherwise on screen.
     * Similar to addNotif but used as a secondary set of notifications that may display a game mechanic.
     * EG) inventory is full and payer attempts pickup
     */
    public void addWarningNotif(NotificationManager manager, Main game, MapPickup pickup, String message) {
        if (manager == null || message == null || game == null || pickup == null) return;
        manager.queue(new WarningNotification(warningXPos, warningYPos, message, 1f, 1.5f, game));
    }

    /**
     * Creates a notification when the player does something that may not show a visual otherwise on screen.
     */
    public void addNotif(NotificationManager manager, Main game, MapPickup pickup, String message) {
        if (manager == null || message == null || game == null || pickup == null) return;
        manager.queue(new GeneralNotification(notifXPos, notifYPos, message, 1f, 1.5f, game));
    }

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
