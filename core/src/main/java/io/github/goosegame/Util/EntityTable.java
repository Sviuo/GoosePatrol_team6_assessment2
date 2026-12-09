package io.github.goosegame.Util;

import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.Collider;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Entity;

import java.util.*;

public class EntityTable {

    private final Array<Entity> moving_entities;
    private final Array<Collider> collision_entities;
    private final Map<Long , Array<Entity>> cells_Moving;
    private final Map<Long, Array<Entity>> cells_Colliders;
    private final float cellSize = TiledOperations.tile_h;
    private float largestHitbox;

    /**
     * Takes entity parameters and maps them to tiled positions
     * @param player player entity
     * @param geese all geese
     * @param colliders all colliders
     */
    public EntityTable(Player player, Array<Goose> geese, Array<Collider> colliders) {
        moving_entities = new Array<>();
        collision_entities = new Array<>();
        cells_Moving = new HashMap<>();
        cells_Colliders = new HashMap<>();

        moving_entities.addAll(geese);;
        moving_entities.add(player);
        collision_entities.addAll(colliders);


        for (int x = 0; x < TiledOperations.layer_w; ++x)
            for (int y = 0; y < TiledOperations.layer_h; ++y) {
                long pos = position(x, y);

                cells_Moving.put(pos, new Array<>());
                cells_Colliders.put(pos, new Array<>());
            }

        rebuild(player, geese);
        mapCollision();
    }

    /**
     * Rebuilds table - just empties and repopulates all the arrays
     */
    public void rebuild(Player player, Array<Goose> geese) {
        moving_entities.clear();

        moving_entities.addAll(geese);
        moving_entities.add(player);

        largestHitbox = 0f;
        for (Entity entity : moving_entities)
            if (entity.getHitbox_radius() > largestHitbox)
                largestHitbox = entity.getHitbox_radius();

        for (Array<Entity> entities : cells_Moving.values())
            entities.clear();

        populate();
    }

    private void mapCollision() {
        Array<Entity> current;

        for (Entity entity : collision_entities) {
            long pos = position(((int) (entity.getCentreX() / cellSize)),
                ((int) (entity.getCentreY() / cellSize)));

            Array<Entity> bucket = cells_Colliders.get(pos);
            if (bucket != null) {
                current = cells_Colliders.get(pos);
                current.add(entity);
            }
            else {
                continue;
            }
            cells_Colliders.put(pos, current);
        }

    }


    /**
     * Adds all entities in table contents to the table when rebuilding
     */
    private void populate() {
        Array<Entity> current;

        for (Entity entity : moving_entities) {
            long pos = position(((int) (entity.getCentreX() / cellSize)),
                ((int) (entity.getCentreY() / cellSize)));

            Array<Entity> bucket = cells_Moving.get(pos);
            if (bucket != null) {
                current = cells_Moving.get(pos);
                current.add(entity);
            }
            else {
                continue;
            }

            cells_Moving.put(pos, current);
        }
    }

    /**
     * Gets an array of all entities contained in cells within the passed entities hitbox
     * @param entity returns entities near to this one
     */
    public void getNearby(Entity entity, Array<Entity> nearby) {
        nearby.clear();
        long pos = position((int) (entity.getCentreX()/cellSize),
            (int) (entity.getCentreY()/cellSize));

        // +1 because floor div, and we want it to count all boxes in hitbox radius
        int range = (int) (1f + largestHitbox/cellSize);
        for (int i = -1 * range; i <= range; ++i) {
            for (int j = -1 * range; j <= range; ++j){
                long newPos = position(pos_x(pos) + i, pos_y(pos) +j);
                Array<Entity> bucket1 = cells_Moving.get(newPos);
                Array<Entity> bucket2 = cells_Colliders.get(newPos);
                if (bucket1 != null && bucket2 != null) {
                    nearby.addAll(bucket1);
                    nearby.addAll(bucket2);
                }
            }
        }
    }

    public Long getPos(Entity entity) {
        for (Map.Entry<Long, Array<Entity>> entry: cells_Moving.entrySet()) {
            if (entry.getValue().contains(entity, true)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public void getFullContents(Array<Entity> entities) {
        entities.addAll(collision_entities);
        entities.addAll(moving_entities);
    }
    public void getMovingEntities(Array<Entity> entities) {
        entities.addAll(moving_entities);
    }


    public long position(int x, int y) {
        return ((long) x << 32 | (y & 0xFFFFFFFFL));
    }
    public int pos_x(long pos) {
        return (int) (pos >> 32);
    }
    public int pos_y(long pos) {
        return (int) (pos);
    }

}
