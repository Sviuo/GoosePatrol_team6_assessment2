package io.github.goosegame.Util;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Vector3;


/**
 * Class to carry out complex or long operations on Bodies, Entities or WorldObjects
 */
public class ObjectOperations {

    /**
     * Separates 2 overlapping bodies. Actor remains static.
     * @param target moves for the 'actor'
     * @param actor 'actor' the one that remains still
     * @throws IllegalArgumentException if either bodies are null
     */
    public static void separate(Body target, Body actor, float force) throws IllegalArgumentException {
        if (target == null || actor == null) {
            throw new IllegalArgumentException("\nInvalid argument - target and actor cannot be null.\n");
        }

        float dx = target.hitbox.x - actor.hitbox.x;
        float dy = target.hitbox.y - actor.hitbox.y;
        float distSq = dx * dx + dy * dy;
        float minDistance = target.hitbox.radius + actor.hitbox.radius;

        if (distSq > 0f && distSq < minDistance * minDistance) {
            float distance = (float) Math.sqrt(distSq);
            float overlap = minDistance - distance;
            float push = overlap * 0.5f * force;

            target.hitbox.x += (dx / distance) * push;
            target.hitbox.y += (dy / distance) * push;
        }
    }


    /**
     * Checks if a Body is fully off-screen
     * @param body Body to check
     * @param camera camera that defines what is on/off-screen
     * @throws IllegalArgumentException if body is null
     * @return true if off-screen
     */
    public static boolean isOffScreen(Body body, OrthographicCamera camera) throws IllegalArgumentException{
        if (body == null) throw new IllegalArgumentException("Body cannot be null.");
        Vector3 cameraPos = camera.position;
        float height = camera.viewportHeight/2f;
        float width = camera.viewportWidth/2f;

        float x_upper = cameraPos.x + width + body.getWidth()/2f;
        float x_lower = cameraPos.x - width - body.getWidth()/2f;
        float y_upper = cameraPos.y + height + body.getHeight()/2f;
        float y_lower = cameraPos.y - height - body.getHeight()/2f;

        return body.getCentreX() > x_upper || body.getCentreX() < x_lower ||
            body.getCentreY() > y_upper || body.getCentreY() < y_lower;
    }

    /**
     * Checks if a circular region is off-screen
     * @param x centre of circle x pos
     * @param y centre of circle y pos
     * @param radius radius of circle region
     * @param camera camera that defines what is on/off-screen
     * @return true if off-screen
     */
    public static boolean isOffScreen(float x, float y, float radius, OrthographicCamera camera) {
        Vector3 cameraPos = camera.position;
        float height = camera.viewportHeight/2f;
        float width = camera.viewportWidth/2f;

        float x_upper = cameraPos.x + width + radius;
        float x_lower = cameraPos.x - width - radius;
        float y_upper = cameraPos.y + height + radius;
        float y_lower = cameraPos.y - height - radius;

        return x > x_upper || x < x_lower || y > y_upper || y < y_lower;
    }

    public static boolean contains(Circle circle, float x, float y) {
        return circle.contains(x,y);
    }


    public static boolean contains(Body body, float x, float y) {
        return body.hitbox.contains(x, y);
    }

    /**
     * Sets the position of a Body to a 'random' location.
     * @param body Body to set the position of
     * @param width width of spawn area
     * @param height height of spawn area
     * @param border optional exclusion area inside the edge of the spawn area
     * @throws IllegalArgumentException if body is null
     */
    private static void setRandomMapPos(Body body, float width, float height, float border) throws IllegalArgumentException{
        if (body == null) throw new IllegalArgumentException("Body cannot be null.");
        if (border < 0 || width < 0 || height < 0) throw new IllegalArgumentException("Negative values are not allowed.");
        if (border >= width/2f || border >= height/2f) throw new IllegalArgumentException("Border cannot cause the spawn area to become null. Border too large.");
        // If map pos is impossible defaults to the (border, border)
        float scopeW = Math.max(border, width - body.getWidth() - 2f*border);
        float scopeH = Math.max(border, height - body.getHeight() - 2f*border);

        float x = (float) Math.random() * scopeW + border;
        float y = (float) Math.random() * scopeH + border;

        body.setCentreX(x);
        body.setCentreY(y);
    }

}
