package io.github.goosegame.Util;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.*;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.WorldObjects.Rock;
import io.github.goosegame.WorldObjects.Tree;


public class ObjectOperations {

    /**
     * Separates 2 overlapping objects. Entity will always be the one acted on as worldObjects SHOULD be static and not able to be moved
     * @param target moves for the 'actor'
     * @param obj 'actor' the one that remains still
     * @throws  IllegalArgumentException when obj is not of type Entity or WorldObject
     */
    public static void separate(Entity target, Object obj, float force) throws IllegalArgumentException {
        float distance;
        float minDistance;
        if (obj instanceof Entity actor ) {
             distance= Vector2.dst(target.hitbox.x, target.hitbox.y, actor.hitbox.x, actor.hitbox.y);
             minDistance = target.hitbox.radius + actor.hitbox.radius;

            if (distance < minDistance && distance > 0) {
                float overlap = minDistance - distance;
                // Push each goose away from the other by half the overlap distance
                Vector2 separationDir = new Vector2(target.hitbox.x - actor.hitbox.x, target.hitbox.y - actor.hitbox.y).nor();

                target.hitbox.x += (separationDir.x * (overlap * 0.5f * force));
                target.hitbox.y += separationDir.y * (overlap * 0.5f * force);
            }
        }
        else if (obj instanceof WorldObject actor) {
            distance= Vector2.dst(target.hitbox.x, target.hitbox.y, actor.hitbox.x, actor.hitbox.y);
            minDistance = target.hitbox.radius + actor.hitbox.radius;

            if (distance < minDistance && distance > 0) {
                float overlap = minDistance - distance;
                // Push each goose away from the other by half the overlap distance
                Vector2 separationDir = new Vector2(target.hitbox.x - actor.hitbox.x, target.hitbox.y - actor.hitbox.y).nor();

                target.hitbox.x += separationDir.x * (overlap * 0.5f * force);
                target.hitbox.y += separationDir.y * (overlap * 0.5f * force);
            }
        }
        else {
            throw new IllegalArgumentException("\nInvalid type - Object passed was not instanceof WorldObject or Entity.\n");
        }
    }

    /**
     * Places object on map. Checks for valid placement by checking for overlapping hitboxs
     * @param obj object to check
     * @param geese goose entities to check
     * @param worldObjects worldObjects to check
     * @param player player entity to check
     */
    public static void placeObject(Object obj, Array<Goose> geese, Array<WorldObject> worldObjects, Player player) {
        boolean valid = false;
        while (!valid) {
            setMapPos(obj, player);
            valid = (isValid(obj, geese, worldObjects, player));
        }
    }



    // --- Helper methods --- //

    /**
     * Sets the position of an object to a 'random' location.
     * @param obj object to set the position of
     * @param player player object
     * @throws IllegalArgumentException when obj is not of type Entity or WorldObject
     */
    private static void setMapPos(Object obj, Player player) throws IllegalArgumentException {
        float border = 50f;                        // creates a bit of space around the edge of the map where things won't spawn
        float x;
        float y;

        if (obj instanceof Entity entity) {
            x = (float) Math.random() * (GameScreen.WORLD_WIDTH - entity.getWidth() - 2*border);
            y = (float) Math.random() * (GameScreen.WORLD_HEIGHT - entity.getHeight() - 2*border);

            x += border;
            y += border;

            entity.setCentreX(x);
            entity.setCentreY(y);
        }
        else if (obj instanceof WorldObject worldObject) {
            x = (float) Math.random() * (GameScreen.WORLD_WIDTH - worldObject.getWidth() - 2*border);
            y = (float) Math.random() * (GameScreen.WORLD_HEIGHT - worldObject.getHeight() - 2*border);

            x += border;
            y += border;

            worldObject.setCentreX(x);
            worldObject.setCentreY(y);
        }
        else {
            throw new IllegalArgumentException("\nInvalid type - Object passed was not instanceof WorldObject or Entity.\n");
        }
    }

    /**
     * Return true if another object is overlapping obj
     * @param obj object we are setting the pos of
     * @param geese goose entities to be checked
     * @param worldObjects worldObjects to be checked
     * @param player player object to be checked
     * @return overlaps true/false
     * @throws IllegalArgumentException when obj is not of type Entity or WorldObject
     */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    //  ^^ yes we do always invert it, but for readability
    // isOverlapping SHOULD return true when overlapping - not false.
    private static boolean isValid(Object obj, Array<Goose> geese, Array<WorldObject> worldObjects, Player player) throws IllegalArgumentException {
        if (obj instanceof Entity entity) {
            if (!TiledOperations.propertyAppliesAbsolute(entity, "water"))
                return false;

            if (entity.overlaps(player)) return false;

            for (int i = 0; i < geese.size; ++i) {
                if (entity.overlaps(geese.get(i))) {
                    return false;
                }
            }
            for (int i = 0; i < worldObjects.size; ++i) {
                if (entity.overlaps(worldObjects.get(i))) {
                    return false;
                }
            }
            return true;
        } else if (obj instanceof WorldObject worldObject) {

            if (TiledOperations.propertyApplies(worldObject, "water") || TiledOperations.propertyAppliesAbsolute(worldObject, "building"))
                return false;

            if (worldObject.overlaps(player)) return false;

            for (int i = 0; i < geese.size; ++i) {
                if (worldObject.overlaps(geese.get(i))) {
                    return false;
                }
            }
            for (int i = 0; i < worldObjects.size; ++i) {
                if (worldObject.overlaps(worldObjects.get(i))) {
                    return false;
                }
            }

            if (worldObject instanceof Rock) return (TiledOperations.propertyAppliesAbsolute(worldObject, "rock"));
            if (worldObject instanceof Tree) return (TiledOperations.propertyAppliesAbsolute(worldObject, "tree"));

            return true; // incase new object passed in so while loop doesn't cause game to hang
        } else {
            throw new IllegalArgumentException("\nInvalid type - Object passed was not instanceof WorldObject or Entity.\n");
        }
    }
}
