package io.github.goosegame.Animation;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.Entity;

/**
 * Bundles together animations - may associate them with an entity
 */
public class AnimationManager {

    private final Array<Animator> animations;
    private final Entity entity;
    private TextureRegion currentTexture;

    /**
     * Creates an animation manager with an entity attached
     * @param entity attached entity
     */
    public AnimationManager(Entity entity) {
        animations = new Array<>();
        this.entity = entity;
    }

    /**
     * Creates an animation manager with no entity attached
     */
    public AnimationManager() {
        animations = new Array<>();
        entity = null;
    }


    /**
     * Animates requested animation and resets all others
     * If entity is attached its texture is set
     * @param delta time since last render frame
     * @param tag tag to identify the animation by
     */
    public void animate(float delta, String tag) {
        for (Animator animation : animations) {
            if (animation.getTag().equals(tag) ) {
                currentTexture = animation.animate(delta);
                if (entity != null) entity.setTexture(currentTexture);
            } else {
                animation.reset();
            }
        }
    }

    /**
     * Adds animation to grouping
     * @param animation to be added
     */
    public void add(Animator animation) {
        animations.add(animation);
    }


}
