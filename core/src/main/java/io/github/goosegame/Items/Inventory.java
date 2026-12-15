package io.github.goosegame.Items;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Null;


/**
 * Class to express and to draw the players inventory
 */
public class Inventory {
    // Drawing constants
    private final int BORDER = 15;                    // border around edge of screen
    private final int SLOT_SIZE = 100;                // Size of square slot
    private final int slot_x = BORDER;                // Starting x value for where the slots are drawn
    private final int slot_y = BORDER;                // Starting y value for where the slots are drawn
    private final int SPACING = BORDER + SLOT_SIZE;   // Spacing between slots

    // Inventory constants
    private final int MAX_AMOUNT = 30;            // Default MAX just to create the room - Items can have individual Maximums
    private final int MAX_SLOTS = 10;             // Max Inventory slots

    private final Array<Item> items = new Array<>(true, MAX_SLOTS);  // Items currently held
    private final int[] amounts;                                            // Amounts corresponding to each item slot
    // Each item can have MAX_AMOUNT states: 1 for each copy of the item


    public Inventory(int slots) throws IllegalArgumentException{
        if (slots > MAX_SLOTS || slots < 1)
            throw new IllegalArgumentException("Slots cannot be >MAX_SLOTS or <1\n");
        amounts = new int[slots];

        for (int i = 0; i < slots; ++i) {
            items.add(null);
        }
    }


    // --- INVENTORY OPERATIONS --- //

    /**
     * Removes a number of specified item from inventory. Returns the number successfully removed
     * @param item item to remove
     * @param number amount to remove
     * @return number removed
     * @throws IllegalArgumentException if item null or number not positive integer
     */
    public int removeItem(Item item, int number) throws IllegalArgumentException {
        if (item == null || number <= 0) throw new IllegalArgumentException("Item cannot be null and amount must be a positive integer\n");
        if (!itemInInventory(item)) return 0;

        int index = getIndex(item);
        int removed = number;

        // if we are about to remove all of one item set item to null
        // else just reduce the amount stored
        if (amounts[index] <= number) {
            removed = amounts[index];
            items.set(index, null);
            amounts[index] = 0;

        }
        else {
            amounts[index] -= number;
        }


        return removed;
    }

    /**
     * Adds item to inventory. Checks if it can stack and if the amount of that item has reach its maximum.
     * Also checks the parameters are valid. If adding copies take the items amount over its max -
     * The extra copies will be ignored and not added.
     *
     * @param item         item to add
     * @param copies       number of that item to add
     * @return copies accepted and added
     */
    public int addItem(Item item, int copies) {
        if (item == null) return 0;                                           // checks item isn't null
        if (copies <= 0) return 0;                                            // checks copies is a positive integer
        if (item.getMAX_AMOUNT() <= 0 || MAX_AMOUNT < item.getMAX_AMOUNT())   // throws an exception when MAX_AMOUNT is an illegal value
            throw new IllegalArgumentException("Item has an illegal Maximum\n");

        Item currentItem;                         // current item in Items
        boolean stacks = item.isStackable();      // can the current item stack or not
        boolean hasItem = itemInInventory(item);  // is the item already present in inventory

        // Can't have more than 1 item if it doesn't stack
        if (!stacks && copies > 1) return 0;

        // Iterate through all arrays and edit them accordingly
        for (int i = 0; i < amounts.length; ++i) {
            currentItem = items.get(i);
            if (stacks) {
                if (hasItem && currentItem != null) {
                    if (item.getClass().equals(currentItem.getClass())) {
                        if (amounts[i] >= item.getMAX_AMOUNT())
                            return 0;
                        return setItem(i, item, copies);

                    }
                } else {
                    if (currentItem == null) {
                        return setItem(i, item, copies);
                    }
                }
            } else {
                if (currentItem == null) {
                    return setItem(i, item, copies);

                }
            }
        }
        return 0;
    }

    /**
     * Takes parameters and sets arrays with values. Assumes the item has already been checked and can
     * be placed at the index without issue.
     *
     * @param index        inventory position
     * @param item         item to be set
     * @param amount       amount of item to be added to inventory
     * @return number of copies accepted
     */
    private int setItem(int index, Item item,  int amount) {

        int MAX = item.getMAX_AMOUNT();
        int oldAmount = amounts[index];

        int total = oldAmount + amount;

        if (total > MAX) {
            total = MAX;
        }

        // Set amount and add item
        amounts[index] = total;
        items.set(index, item);

        return total-oldAmount;
    }

    /**
     * Checks if that passed item exists in inventory
     *
     * @param item item to bec checked
     * @return true if item exists in inventory
     */
    public boolean itemInInventory(Item item) throws IllegalArgumentException{
        if (item == null) throw new IllegalArgumentException("Item cannot be null");
        for (int i = 0; i < amounts.length; ++i) {
            if (items.get(i) != null && item.getClass().equals(items.get(i).getClass()))
                return true;
        }
        return false;
    }

    /**
     * @return number of empty slots in inventory
     */
    public int emptySlots() {
        int empty = 0;
        for (int i = 0; i < amounts.length; ++i) {
            if (items.get(i) == null)
                ++empty;
        }
        return empty;
    }

    /**
     * Helper function - Gets internal index of item
     * @param item index of this item is returned
     * @return index for use in item array or amount array
     */
    private int getIndex(Item item) {
        int index = 0;
        for (int i = 0; i < items.size; ++i)
            if (items.get(i) != null && item.getClass().equals(items.get(i).getClass()))
                index = i;
        return index;
    }

    /**
     * Gets the number of an item held in inventory
     * @param item item to check
     * @return number of the item held——
     */
    public int getAmount(Item item) {
        int index = getIndex(item);
        return amounts[index];
    }

    /**
     * Returns item if there is one at slot
     * @param slot index in items
     * @return item
     */
    @Null
    public Item getItemAt(int slot) {
        return items.get(slot);
    }

    @Null
     public Array<Item> getItems() {
        return items;
     }

    // --- DRAW METHODS --- //

    /**
     * Draws all inventory slots and Item icons
     * @param shapeRenderer to draw slots
     * @param batch to draw icons and perhaps text denoting how many of an item are left
     */
    public void drawSlots(ShapeRenderer shapeRenderer, SpriteBatch batch) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.4f, 0.4f, 0.4f, 0.4f);
        for (int i = 0; i <= items.size; ++i) shapeRenderer.rect(slot_x + (i * SPACING), slot_y, SLOT_SIZE, SLOT_SIZE);
        shapeRenderer.end();

        Gdx.gl.glLineWidth(5);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 0.4f);
        for (int i = 0; i <= items.size; ++i) shapeRenderer.rect(slot_x + (i * SPACING), slot_y, SLOT_SIZE, SLOT_SIZE);
        shapeRenderer.end();
        Gdx.gl.glEnable(GL20.GL_BLEND);

        batch.begin();
        for (int i = 0; i < items.size; ++i){
            Item item = items.get(i);
            if (item != null) batch.draw(item.getTexture(), slot_x + (i * SPACING), slot_y, SLOT_SIZE, SLOT_SIZE);
        }
        batch.end();
    }
}
