package io.github.goosegame.Util;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.*;


public class ObjectOperations {

    public static void separate(Entity target, Object actor) {
        float distance;
        float minDistance;
        if (actor instanceof Entity) {
             distance= Vector2.dst(target.hitbox.x, target.hitbox.y, ((Entity)actor).hitbox.x, ((Entity)actor).hitbox.y);
             minDistance = target.hitbox.radius + ((Entity)actor).hitbox.radius;

            if (distance < minDistance && distance > 0) {
                float overlap = minDistance - distance;
                // Push each goose away from the other by half the overlap distance
                Vector2 separationDir = new Vector2(target.hitbox.x - ((Entity)actor).hitbox.x, target.hitbox.y - ((Entity)actor).hitbox.y).nor();

                target.hitbox.x += separationDir.x * (overlap * 0.5f);
                target.hitbox.y += separationDir.y * (overlap * 0.5f);
            }
        }
    }

    public static void separate(Entity target, WorldObject actor) {
        float distance = Vector2.dst(target.hitbox.x, target.hitbox.y, actor.hitbox.x, actor.hitbox.y);
        float minDistance = target.hitbox.radius + actor.hitbox.radius;

        if (distance < minDistance && distance > 0) {
            float overlap = minDistance - distance;
            // Push each goose away from the other by half the overlap distance
            Vector2 separationDir = new Vector2(target.hitbox.x - actor.hitbox.x, target.hitbox.y - actor.hitbox.y).nor();

            target.hitbox.x += separationDir.x * (overlap * 0.5f);
            target.hitbox.y += separationDir.y * (overlap * 0.5f);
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
            valid = (!isOverlapping(obj, geese, worldObjects, player));
        }
    }

    /**
     * Sets the position of an object to a 'random' location.
     * @param obj object to set the position of
     * @param player player object
     * @throws IllegalArgumentException when obj is not of type Entity or WorldObject
     */
    private static void setMapPos(Object obj, Player player) throws IllegalArgumentException {

        float playerRange = player.getWidth()*2; // stops things spawning too close to player - better than a value as it scales with the player

        float x;
        float y;

        if (obj instanceof Entity) {
            x = (float) Math.random() * GameScreen.WORLD_WIDTH/2f - ((Entity) obj).getWidth();
            y = (float) Math.random() * GameScreen.WORLD_HEIGHT/2f - ((Entity) obj).getHeight();

            y += playerRange;
            x += playerRange;

            if (Math.random() > 0.5) {
                x *= -1;
            }
            if (Math.random() > 0.5) {
                y *= -1;
            }
            ((Entity) obj).setCentreX(x);
            ((Entity) obj).setCentreY(y);
        }
        else if (obj instanceof WorldObject) {
            x = (float) Math.random() * (GameScreen.WORLD_WIDTH/2f - ((WorldObject) obj).getWidth());
            y = (float) Math.random() * (GameScreen.WORLD_HEIGHT/2f - ((WorldObject) obj).getHeight());

            x += playerRange;
            y += playerRange;

            if (Math.random() > 0.5) {
                x *= -1;
            }
            if (Math.random() > 0.5) {
                y *= -1;
            }
            ((WorldObject) obj).setCentreX(x);
            ((WorldObject) obj).setCentreY(y);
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
    private static boolean isOverlapping(Object obj, Array<Goose> geese, Array<WorldObject> worldObjects, Player player) throws IllegalArgumentException {
        if (obj instanceof Entity) {
            if (((Entity) obj).overlaps(player)) return true;

            for (int i = 0; i < geese.size; ++i) {
                if (((Entity) obj).overlaps(geese.get(i))) {
                    return true;
                }
            }
            for (int i = 0; i < worldObjects.size; ++i) {
                if (((Entity) obj).overlaps(worldObjects.get(i))) {
                    return true;
                }
            }
            return false;
        }
        else if(obj instanceof WorldObject) {
            if (((WorldObject) obj).overlaps(player)) return true;

            for (int i = 0; i < geese.size; ++i) {
                if (((WorldObject) obj).overlaps(geese.get(i))) {
                    return true;
                }
            }
            for (int i = 0; i < worldObjects.size; ++i) {
                if (((WorldObject) obj).overlaps(worldObjects.get(i))) {
                    return true;
                }
            }
            return false;
        }
        else {
            throw new IllegalArgumentException("\nInvalid type - Object passed was not instanceof WorldObject or Entity.\n");
        }
    }
}
