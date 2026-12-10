package io.github.goosegame.Util;

import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.Collider;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Entity;

public class EntityTable {

    private final Array<Collider> collision_entities;              // stores all collider entities - doesn't change as colliders are static
    private final Array<Entity> other_entities;                    // stores non-collider entities sorted  by cell
    private final Array<Collider>[] colliders_cells;               // stores all collider entities sorted by cell
    private final Array<Entity>[] entity_cells;                    // stores all non-collider entities - doesn't change ^^

    private final int rows = TiledOperations.layer_h;              // size of array
    private final int cols = TiledOperations.layer_w;              // size of array
    private static final float cellSize = TiledOperations.tile_h;  // size of 'buckets' we use - affects performance a lot

    private float largestHitbox;                                   // keeps track of largest hitbox - don't want collisions to not be detected and equally don't want to check entities too far away

    /**
     * Takes entity parameters and adds them to arrays
     * @param player player entity
     * @param geese all geese
     * @param colliders all colliders
     */
    @SuppressWarnings("unchecked")
    // Compiler cant check that all members of array are Collider/Entity
    // we don't put anything else in the arrays other than Entities and Colliders so just suppress warning
    public EntityTable(Player player, Array<Goose> geese, Array<Collider> colliders) {
        // arrays just containing the entities
        other_entities = new Array<>();
        collision_entities = new Array<>(true ,colliders.size);

        // initialize arrays
        colliders_cells = new Array[rows * cols];
        entity_cells = new Array[rows * cols];

        // creates all the empty buckets for each cell
        for (int i = 0; i < entity_cells.length; ++i){
            colliders_cells[i] = new Array<>(false, 4);  // arbitrary number - shouldn't grow too large
            entity_cells[i] = new Array<>(false, 4);
        }

        // add all entities - colliders only added once and never again as they're static
        other_entities.addAll(geese);
        other_entities.add(player);
        collision_entities.addAll(colliders);

        mapCollision();
        populate();
    }

    /**
     * Clears and rebuilds the table - colliders not touched
     */
    public void rebuild(Player player, Array<Goose> geese) {
        other_entities.clear();
        other_entities.addAll(geese);
        other_entities.add(player);

        populate();
    }

    /**
     * Fills collider_cells array with collider objects indexed by position (y * mapWidth(in cells)) + x
     * doesn't get called again other than at the beginning
     */
    private void mapCollision() {
        // adds entity to its correct array based on which cell its center is in
        for (Collider entity : collision_entities) {
            if (!isInBounds(getCellX(entity), getCellY(entity))) continue;

            // 0 bottom left of map - MAX top right of map
            int position_index = getPosIndex(entity);
            if (colliders_cells[position_index] != null)
                colliders_cells[position_index].add(entity);
        }
    }


    /**
     * Adds all entities in table contents to the table when rebuilding
     */
    private void populate() {
        // can definitely be removed and found elsewhere
        for (Entity entity : other_entities)
            if (entity.getHitbox_radius() > largestHitbox)
                largestHitbox = entity.getHitbox_radius();

        // clear used cells
        for (Array<Entity> entityCell : entity_cells) {
            if (!entityCell.isEmpty())
                entityCell.clear();
        }

        // adds entity to its correct array
        for (Entity entity : other_entities) {
            int position_index = getPosIndex(entity);

            if (entity_cells[position_index] != null && isInBounds(getCellX(entity), getCellY(entity))) {
                entity_cells[position_index].add(entity);
            }
        }
    }

    /**
     * Gets an array of all entities contained in cells within the passed entities hitbox
     * @param entity returns entities near to this one
     * @param nearby array that we clear and then add to
     */
    public void getNearby(Entity entity, Array<Entity> nearby) {
        if (!nearby.isEmpty())
            nearby.clear();

        // get position of entity and the range we are checking in
        int centreX = getCellX(entity);
        int centreY = getCellY(entity);
        int range = (int) ((largestHitbox/cellSize) + entity.getHitbox_radius()/cellSize);

        // adds all entities inside the map boundary to array passed in
        for (int x = centreX-range; x <= centreX+range; ++x) {
            for (int y = centreY-range; y <= centreY+range; ++y) {

                if (!isInBounds(x, y))
                    continue;

                // add all entities from each cell we check
                int index = getPosIndex(x, y);
                nearby.addAll(entity_cells[index]);
                nearby.addAll(colliders_cells[index]);
            }
        }
    }

    /**
     * Gets an array of all entities within search radius from point x,y in world co-ordinates
     * @param x world x pos
     * @param y world y pos
     * @param search_radius radius to check for entities
     * @param nearby array that we clear and then add to
     */
    public void getNearby(float x, float y, float search_radius, Array<Entity> nearby) {
        if (!nearby.isEmpty())
            nearby.clear();

        // get position of entity and the range we are checking in
        int centreX = (int) (x /cellSize);
        int centreY = (int) (y /cellSize);

        int range = (int) (search_radius/cellSize);

        // adds all entities inside the map boundary to array passed in
        for (int i = centreX-range; i <= centreX+range; ++i) {
            for (int j = centreY-range; j <= centreY+range; ++j) {

                if (!isInBounds(i, j))
                    continue;

                // add all entities from each cell we check
                int index = getPosIndex(i, j);
                nearby.addAll(entity_cells[index]);
                nearby.addAll(colliders_cells[index]);
            }
        }
    }

    /**
     * Adds entities to passed array, if not valid position then no entities are passed
     * @param x world x pos
     * @param y world y pos
     * @param entities entity array
     */
    public void getEntitiesAt(float x, float y, Array<Entity> entities) {
        if (!isInBounds((int)(x/cellSize), (int)(y/cellSize)))
            return;
        entities.addAll(colliders_cells[getPosIndex((int) (x/cellSize) , (int) (y/cellSize))]);
        entities.addAll(entity_cells[getPosIndex((int) (x/cellSize) , (int) (y/cellSize))]);
    }

    public void getAllContents(Array<Entity> entities) {
        entities.addAll(collision_entities);
        entities.addAll(other_entities);
    }

    public void getAllNoneColliders(Array<Entity> entities) {
        entities.addAll(other_entities);
    }

    public static float getCellSize() {
        return cellSize;
    }

    private int getPosIndex(int x, int y) {
        return y*cols + x;
    }

    private int getPosIndex(Entity entity) {
        return getCellY(entity)*cols + getCellX(entity);
    }

    private int getCellX(Entity entity){
        return ((int) (entity.getCentreX()/cellSize));
    }

    private int getCellY(Entity entity){
        return ((int) (entity.getCentreY()/cellSize));
    }

    private boolean isInBounds(int x, int y){
        return (x >= 0 && y >= 0 &&
            x < cols && y < rows);
    }
}
