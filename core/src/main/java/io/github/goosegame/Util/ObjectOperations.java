package io.github.goosegame.Util;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Entities.Entity;
import io.github.goosegame.Items.Inventory;
import io.github.goosegame.Screens.GameScreen;
import io.github.goosegame.Screens.Screen;
import io.github.goosegame.WorldObjects.WorldObject;
import io.github.goosegame.WorldObjects.Rock;
import io.github.goosegame.WorldObjects.Tree;


public class ObjectOperations {

    private static Player player;
    private static Array<Goose> geese;
    private static Array<WorldObject> worldObjects;
    private static Inventory inventory;


    public static void initialise(Player p, Array<Goose> g, Array<WorldObject> wObj, Inventory i) {
        player = p;
        geese = g;
        worldObjects = wObj;
        inventory = i;
    }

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
     * Places object on map. Checks for valid placement by checking for overlapping hitboxes
     * @param obj object to check
     */
    public static void placeObject(Object obj) {
        boolean valid = false;
        while (!valid) {
            setMapPos(obj);
            valid = (isValid(obj));
        }
    }

    /**
     * Unsticks goose
     * @param goose stuck goose
     */
    public static void unstickGoose(Goose goose) {
        if (goose.isStuck()) placeObjectOffScreen(goose);
        goose.unstuck();
    }

    /**
     * Places object on map off-screen from the player. Checks for valid placement by checking for overlapping hitboxes
     * @param obj object to check
     */
    public static void placeObjectOffScreen(Object obj) throws IllegalArgumentException{
        boolean valid = false;
        while (!valid) {

            setMapPos(obj);

            // checks if Entity is off-screen and valid
            if (obj instanceof Entity entity) {

                // if off-screen then placement location *might* be valid
                if (isOffScreen(entity, entity.getCurrentScreen())) valid = true;

                // as long as not touching building spawn location allowed
                if (TiledOperations.propertyApplies(entity, "building")) {
                    valid = false;
                }
            }
            else{
                throw new IllegalArgumentException("\nInvalid type - Object passed was not instanceof WorldObject or Entity.\n");
            }
        }
    }


    // Checks if an object is 'off-Screen'
    public static boolean isOffScreen(Object obj, Screen screen) throws IllegalArgumentException {
        Vector3 cameraPos = screen.getMainCamera().position;
        float height = screen.getMainCamera().viewportHeight/2f;
        float width = screen.getMainCamera().viewportWidth/2f;

        if (obj instanceof Entity entity) {
            float x_upper = cameraPos.x + width + entity.getWidth()/2f;
            float x_lower = cameraPos.x - width - entity.getWidth()/2f;
            float y_upper = cameraPos.y + height + entity.getHeight()/2f;
            float y_lower = cameraPos.y - height - entity.getHeight()/2f;

            return entity.getCentreX() > x_upper || entity.getCentreX() < x_lower ||
                entity.getCentreY() > y_upper || entity.getCentreY() < y_lower;
        }
        else if (obj instanceof WorldObject worldObject) {
            float x_upper = cameraPos.x + width + worldObject.getWidth()/2f;
            float x_lower = cameraPos.x - width - worldObject.getWidth()/2f;
            float y_upper = cameraPos.y + height + worldObject.getHeight()/2f;
            float y_lower = cameraPos.y - height - worldObject.getHeight()/2f;

            return worldObject.getCentreX() > x_upper || worldObject.getCentreX() < x_lower ||
                worldObject.getCentreY() > y_upper || worldObject.getCentreY() < y_lower;
        }
        else {
            throw new IllegalArgumentException("\nInvalid type - Object passed was not instanceof WorldObject or Entity.\n");
        }
    }

    // Checks if a circular region is 'off-screen'
    public static boolean isOffScreen(float x, float y, float radius, Screen screen) {
        float height = screen.getMainCamera().viewportHeight/2f;
        float width = screen.getMainCamera().viewportWidth/2f;

        float x_upper = x + width + radius;
        float x_lower = x - width - radius;
        float y_upper = y + height + radius;
        float y_lower = y - height - radius;

        return x > x_upper || x < x_lower || y > y_upper || y < y_lower;
    }



    // --- Helper methods --- //

    /**
     * Sets the position of an object to a 'random' location.
     * @param obj object to set the position of
     * @throws IllegalArgumentException when obj is not of type Entity or WorldObject
     */
    private static void setMapPos(Object obj) throws IllegalArgumentException {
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
     * @return overlaps true/false
     * @throws IllegalArgumentException when obj is not of type Entity or WorldObject
     */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    //  ^^ yes we do always invert it, but for readability
    // isValid SHOULD return true when overlapping - not false.
    private static boolean isValid(Object obj) throws IllegalArgumentException {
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

            if (TiledOperations.propertyApplies(worldObject, "water") || TiledOperations.propertyApplies(worldObject, "building"))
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
