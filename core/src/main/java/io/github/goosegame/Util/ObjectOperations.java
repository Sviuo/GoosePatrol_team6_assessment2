package io.github.goosegame.Util;

import com.badlogic.gdx.math.Vector2;
import io.github.goosegame.Entity;
import io.github.goosegame.WorldObject;

public class ObjectOperations {
    public static void separate(Entity target, Entity actor) {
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
}
