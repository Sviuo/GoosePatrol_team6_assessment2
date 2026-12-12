package io.github.goosegame.Animation;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import io.github.goosegame.Entities.Entity;

/**
 * Bundles together animations - may associate them with an entity
 */
public class AnimationManager implements Disposable {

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
     * If No entity is attached to manager, returns texture instead
     * @param delta time since last render frame
     * @param tag tag to identify the animation by
     * @return null when enitity attached - return texture when no entity attached
     */
    public TextureRegion animate(float delta, String tag) {
        for (Animator animation : animations) {
            if (animation.getTag().equals(tag) ) {
                currentTexture = animation.animate(delta);

                if (entity != null) entity.setDrawnTexture(currentTexture);
                else return currentTexture;

            } else {
                animation.reset();
            }
        }
        return null;
    }

    /**
     * Adds animation to grouping
     * @param animation to be added
     */
    public void add(Animator animation) {
        animations.add(animation);
    }


    public Array<Animator> getAnimations() {
        return  animations;
    }

    @Override
    public void dispose() {
        for (Animator animator : animations) {
            animator.getCurrentTexture().getTexture().dispose();
        }
    }
}
