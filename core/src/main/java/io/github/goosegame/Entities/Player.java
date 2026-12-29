package io.github.goosegame.Entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.goosegame.Items.Inventory;
import io.github.goosegame.Items.Item;
import io.github.goosegame.Main;
import io.github.goosegame.Notifications_Achievements.GeneralNotification;
import io.github.goosegame.Notifications_Achievements.NotificationManager;
import io.github.goosegame.Notifications_Achievements.WarningNotification;

public class Player extends Entity {

    // Scoring
    private int currentScore;                                                     // current score of player
    private int achieveScore;                                                     // accumulated score from achievements
    private int eventScore;                                                       // accumulated score from events
    private int itemScore;                                                        // accumulated score from item usage

    // World attributes
    private final float worldWidth;                                               // current worldWidth
    private final float worldHeight;                                              // current worldHeight

    // Local references
    private final Main game;                                                      // local reference to Main
    private final Inventory inventory;                                            // players inventory

    // Notification related variables
    private float invalidInputCooldown = 0;                                       // prevents the player from making too many invalid inputs and causing lots of notifications
    private String warningMessage;                                                // message warning
    private final NotificationManager warningNotifications;                       // player triggered warnings
    private final float warningXPos = 0.5f;                                       // relative pos 0.0 to 1.0
    private final float warningYPos = 0.68f;                                      // relative pos 0.0 to 1.0

    private String scoreMessage;                                                  // score change amount
    private final NotificationManager scoreNotifications;                         // score change notifications
    private final float scoreXPos = 0.45f;                                         // relative pos 0.0 to 1.0
    private final float scoreYPos = 0.45f;                                         // relative pos 0.0 to 1.0

    // Player specific Constants/ Attributes
    private static final float hitboxOffsetX = 0f;
    private static final float hitboxOffsetY = -13.5f;
    private static final float BASE_RADIUS = 7f;         // base radius - is scaled by constructor
    private static final float SLOWED_MULTI = 0.7f;      // slowness multiplier
    private static final float SPEED = 100f;             // base speed
    private boolean slowed;                              // true when player is slowed


    /**
     * Default start pos is (0,0)
     * @param scale scale of player - scales hitbox too
     */
    public Player(float startX, float startY, float scale, float worldWidth, float worldHeight, Inventory inventory, Texture idle_sheet, Texture toward_sheet, Texture away_sheet, Texture left_sheet, Texture right_sheet, Main game) {
        super(startX, startY, BASE_RADIUS, scale, hitboxOffsetX, hitboxOffsetY);
        warningNotifications = new NotificationManager();
        scoreNotifications = new NotificationManager();
        this.game = game;
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        this.inventory = inventory;

        addAnimationTexture(toward_sheet, 1, 4, 6 , "forward");
        addAnimationTexture(idle_sheet, 1, 2, 2, "idle");
        addAnimationTexture(away_sheet, 1, 4, 6, "away");
        addAnimationTexture(left_sheet, 1, 4, 6, "left");
        addAnimationTexture(right_sheet, 1, 4, 6, "right");
    }

    // --- Methods --- //
    @Override
    public void update(float delta) {
        if (invalidInputCooldown > 0) invalidInputCooldown -= delta;

        // Checks for score change and makes a notification of it if there is a change
        if (currentScore != getScore()) {
            // Sets pos to a 0.2x0.2 region on the centre of the screen
            scoreMessage = Integer.toString(getScore() - currentScore);
            if (getScore() > currentScore) scoreMessage = "+" + scoreMessage;
            scoreNotifications.queue(new GeneralNotification(scoreXPos + (float)Math.random()/10f , scoreYPos + (float)Math.random()/10f, scoreMessage, 0.8f, 1.2f, game));
        }
        currentScore = getScore();

        // Gets current speed
        float speed = slowed ? SPEED * SLOWED_MULTI : SPEED;

        // Checks each item to see if it needs to be used based on inputs
        if (inventory != null) {
            int maxKeySlots = Math.min(inventory.getSlotCount(), 9);
            for (int i = 0; i < maxKeySlots; ++i) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + i)) {
                    Item item = inventory.getItemAt(i);
                    if (item != null && item.getAmount() > 0) {
                        if (item.getCooldown() > 0 && invalidInputCooldown <= 0) {
                            invalidInputCooldown = 2f;
                            warningMessage = "Item is on Cooldown";
                            warningNotifications.queue(new WarningNotification(warningXPos, warningYPos, warningMessage, 1.5f, 2f, game));
                        } else if (item.getCooldown() <= 0 )
                            item.useItem();
                    }
                }
            }
        }

        // Sets velocity based on input
        velocity.set(0, 0);
        if ((Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) && getCentreY() + (getHeight() / 2f) < worldHeight) {
            velocity.y += 1;
        }
        if ((Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) && getCentreY() - (getHeight() / 2f) > 0) {
            velocity.y -= 1;
        }
        if ((Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) && getCentreX() - (getWidth() / 2f) > 0) {
            velocity.x -= 1;
        }
        if ((Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) && getCentreX() + (getWidth() / 2f) < worldWidth) {
            velocity.x += 1;
        }

        // Animates player based one velocity
        if (velocity.x > 0) {
            animate(delta, "right");
        } else if (velocity.x < 0) {
            animate(delta, "left");
        } else if (velocity.y > 0) {
            animate(delta, "away");
        } else if (velocity.y < 0) {
            animate(delta, "forward");
        } else {
            animate(delta, "idle");
        }

        // Move player
        velocity.nor();
        setCentreX(getCentreX() + velocity.x * speed * delta);
        setCentreY(getCentreY() + velocity.y * speed * delta);

        // Clamp to world boundary
        clampToWorld(worldWidth, worldHeight);
    }

    public void drawNotifications(float delta, SpriteBatch batch) {
        warningNotifications.draw(delta, null, batch);
        scoreNotifications.draw(delta, null, batch);
    }

    public void setSlowed(boolean slowed) {
        this.slowed = slowed;
    }

    public boolean isSlowed() {return slowed;}

    /**
     * Adds amount to eventScore
     * @param amount score value of triggered event - can be negative
     */
    public void addEventScore(int amount) { eventScore += amount; }

    /**
     * Adds amount to itemScore
     * @param amount score for item usage - can be negative
     */
    public void addItemScore(int amount) {itemScore += amount;}

    public void addAchieveScore(int amount) {achieveScore += amount; }

    public int getScore() {
        return itemScore + eventScore + achieveScore;
    }
}
