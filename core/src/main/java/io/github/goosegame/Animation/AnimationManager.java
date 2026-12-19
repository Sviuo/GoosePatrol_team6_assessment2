package io.github.goosegame.Animation;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

/**
 * Bundles together animations - may associate them with an entity
 */
public class AnimationManager {

    private final Array<Animator> animations = new Array<>();    // holds groups of animators
    private TextureRegion currentTexture;                        // current texture for the group

    /**
     * Animates requested animation and resets all others
     * If No entity is attached to manager, returns texture instead
     * @param delta time since last render frame
     * @param tag tag to identify the animation by
     * @return null when enitity attached - return texture when no entity attached
     */
    public TextureRegion animate(float delta, String tag) {
        TextureRegion output = null;
        for (Animator animation : animations) {
            if (animation.getTag().equals(tag) ) {

                currentTexture = animation.animate(delta);
                output = animation.animate(delta);

            } else {
                animation.reset();
            }
        }
        return output;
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

}
