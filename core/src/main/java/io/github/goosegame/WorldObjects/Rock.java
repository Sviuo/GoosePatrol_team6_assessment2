package io.github.goosegame.WorldObjects;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.goosegame.Screens.GameScreen;

public class Rock extends WorldObject {

    private int size;
    private static final float BASE_RADIUS = 14f;
    private static final TextureRegion rockTexture = new TextureRegion(new Texture("WorldObjects/rock.png"));

    public Rock(float n_x, float n_y, float scale) {
        super(n_x, n_y, BASE_RADIUS, scale, true);
        setTexture(rockTexture);
    }

    public Rock(float scale) {
        super(GameScreen.WORLD_CENTRE_X,
            GameScreen.WORLD_CENTRE_Y,
            BASE_RADIUS, scale,
            true);
        setTexture(rockTexture);
    }

    @Override
    public void dispose() {
        texture.getTexture().dispose();
    }
}
