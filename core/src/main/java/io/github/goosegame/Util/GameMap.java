package io.github.goosegame.Util;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import java.util.HashMap;
import java.util.Map;


/**
 * A class containing useful methods for using the tiled map and expressing it. The tiled map is made up of a few different layers. for the campus map for example:
 * ----------------
 *  -- Image layer
 *  -- rockLayer
 *  -- treeLayer
 *  -- buildingLayer
 *  -- waterLayer
 *  --------------
 * Each layer apart from the image layer has a set of tiles that have a property EG) - some tiles on the water layer have the 'waterPresent' property.
 *  - A layer contains only 1 type of property and all tiles that don't have the property will be set to 'null' for that property.
 * This makes checking the property easy as we just check if the cell on that layer is null or not, which isn't TOO expensive.
 *  -Our tiled map is 5X smaller than our 1920x1080 image - this makes all the 'visible pixels' on the map addressable as the image is upscaled and the pixels aren't 1:1
 */
public class GameMap {
    private final TiledMap map;
    private final Map<String, TiledMapTileLayer> layers = new HashMap<>();

    private float tile_w;
    private float tile_h;
    private int layer_w ;
    private int layer_h;
    private float world_w;
    private float world_h;

    public GameMap(TiledMap map) {
        if (map == null) throw new IllegalArgumentException("Valid TiledMap not given.");

        this.map = map;
        boolean dimensionsSet = false;
        for (MapLayer ml : map.getLayers()) {
            if(ml instanceof TiledMapTileLayer layer) {
                String name = layer.getName();
                if (name != null && !name.trim().isEmpty())
                    addLayer(name, layer);

                if (!dimensionsSet) {
                    tile_w = layer.getTileWidth();
                    tile_h = layer.getTileHeight();
                    layer_w = layer.getWidth();
                    layer_h = layer.getHeight();
                    world_w = layer_w * tile_w;
                    world_h = layer_h * tile_h;
                    dimensionsSet = true;
                }
            }
        }

        if(!dimensionsSet) throw new IllegalArgumentException("TiledMap provided contains no tile layers.");
    }

    /**
     * Adds layer details to layer map<>
     * @param name layer name
     * @param layer map layer from TiledMap
     */
    public void addLayer(String name, TiledMapTileLayer layer) {
        if (name == null || layer == null) {
            throw new IllegalArgumentException("Invalid layer and or name. Cannot be null.");
        }
        layers.put(name.trim().toLowerCase(), layer);
    }

    /**
     * Checks GameMap for specified layer by name
     * @param layerName the name of the layer to look up
     * @return true if GameMap contains layer of name given
     */
    public boolean hasLayer(String layerName) {
        if (layerName == null) {
            return false;
        }
        return layers.containsKey(layerName.trim().toLowerCase());
    }

    /**
     * Gets all layer names in current GameMap
     * @return string array containing names
     */
    public Array<String> getLayerNames() {
        Array<String> names = new Array<>();
        for (String key : layers.keySet()) {
            names.add(key);
        }
        return names;
    }

    /**
     * Gets the names of all layers that currently apply to a given body
     * @param body the body we are checking the layers of
     * @return string array containing all the layers of a body
     */
    public Array<String> getLayersAt(Body body) {
        Array<String> found = new Array<>();
        for (Map.Entry<String, TiledMapTileLayer> entry : layers.entrySet()) {
            if (layerApplies(entry.getValue(), body)) {
                found.add(entry.getKey());
            }
        }
        return found;
    }

    /**
     * Gets the names of all layers that currently apply to a given tile
     * @param tileX tile x pos to check
     * @param tileY tile y pos to check
     * @return string array containing all the layers applied to a tile
     */
    public Array<String> getLayersAt(int tileX, int tileY) {
        Array<String> found = new Array<>();
        for (Map.Entry<String, TiledMapTileLayer> entry : layers.entrySet()) {
            if (entry.getValue().getCell(tileX, tileY) != null) {
                found.add(entry.getKey());
            }
        }
        return found;
    }

    /**
     * Gets co-ordinates of all 'edge' tiles in a layer
     * 'edge' - being a tile that is adjacent to at least 1 tile that -
     * doesn't have the specified property
     * @param layerName the layer we are wanting the edges of
     * @return Vector2 array containing all co-ordinats of 'edge' tiles
     */
    public Array<Vector2> getEdgePositions(String layerName) {
        TiledMapTileLayer layer = getLayer(layerName);
        Array<Vector2> edges = new Array<>();
        float tw = layer.getTileWidth();
        float th = layer.getTileHeight();

        for (int y = 0; y < layer.getHeight(); ++y) {
            for (int x = 0; x < layer.getWidth(); ++x) {
                if (layer.getCell(x, y) == null) continue;
                if (isEdge(layer, x, y)) {
                    edges.add(new Vector2(x * tw + tw / 2f, y * th + th / 2f));
                }
            }
        }
        return edges;
    }



    /**
     * Checks at least 1 tile in hotbox has the property
     * @param body Body to check for
     * @param layerName name of layer to check
     * @return true if a tile in radius is in the layer
     */
    public boolean layerApplies(Body body, String layerName) {
        return layerApplies(getLayer(layerName), body);
    }

    /**
     * Checks all tiles in hitbox are in a layer
     * @param body Body to check for
     * @param layerName name of layer to check for
     * @return true if all tiles in radius are in the layer
     */
    public boolean layerAppliesAbsolute(Body body, String layerName) {
        TiledMapTileLayer layer = getLayer(layerName);
        float tw = layer.getTileWidth();
        float th = layer.getTileHeight();
        float x = body.getCentreX();
        float y = body.getCentreY();
        float radius = body.getHitbox_radius();

        int minX = MathUtils.floor((x - radius) / tw);
        int maxX = MathUtils.floor((x + radius) / tw);
        int minY = MathUtils.floor((y - radius) / th);
        int maxY = MathUtils.floor((y + radius) / th);

        for (int tx = minX; tx <= maxX; ++tx) {
            for (int ty = minY; ty <= maxY; ++ty) {
                if (layer.getCell(tx, ty) == null) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Same as above method but works for a given point not just a body
     * @param x centre of circular region x pos
     * @param y centre of circular region y pos
     * @param radius radius of circular region
     * @param layerName name of layer that must apply
     * @return true if all tiles in region apply
     */
    public boolean layerAppliesAbsolute(float x, float y, float radius, String layerName) {
        TiledMapTileLayer layer = getLayer(layerName);
        float tw = layer.getTileWidth();
        float th = layer.getTileHeight();

        int minX = MathUtils.floor((x - radius) / tw);
        int maxX = MathUtils.floor((x + radius) / tw);
        int minY = MathUtils.floor((y - radius) / th);
        int maxY = MathUtils.floor((y + radius) / th);

        for (int tx = minX; tx <= maxX; ++tx) {
            for (int ty = minY; ty <= maxY; ++ty) {
                if (layer.getCell(tx, ty) == null) {
                    return false;
                }
            }
        }
        return true;
    }


    /**
     * Checks if a tile has a given layer
     * @param layerName layer to check for
     * @param x
     * @param y
     * @return true when has layer
     */
    public boolean hasLayer(String layerName, int x, int y) {
        return getLayer(layerName).getCell(x, y) != null;
    }


    /**
     *  An edge is a tile that has at least one null tile surrounding it.
     *  Checks all neighbors and only returns true if at least 1 neighbor is null
     *  - (doesn't have layer meaning it's an edge tile)
     * @param layer the current layer
     * @param x pos of tile
     * @param y pos of tile
     * @return true if deemed an 'edge'
     */
    public static boolean isEdge(TiledMapTileLayer layer, int x, int y) {
        return (
            layer.getCell(x-1, y-1) == null || layer.getCell(x+1, y+1) == null ||
            layer.getCell(x-1, y) == null || layer.getCell(x, y-1) == null ||
            layer.getCell(x+1, y) == null || layer.getCell(x, y+1) == null ||
            layer.getCell(x+1, y-1) == null || layer.getCell(x-1, y+1) == null
        );
    }

    // --- Helper methods --- //
    private boolean layerApplies(TiledMapTileLayer layer, Body body) {
        float tw = layer.getTileWidth();
        float th = layer.getTileHeight();
        float x = body.getCentreX();
        float y = body.getCentreY();
        float radius = body.getHitbox_radius();

        int minX = MathUtils.floor((x - radius) / tw);
        int maxX = MathUtils.floor((x + radius) / tw);
        int minY = MathUtils.floor((y - radius) / th);
        int maxY = MathUtils.floor((y + radius) / th);

        for (int tx = minX; tx <= maxX; ++tx) {
            for (int ty = minY; ty <= maxY; ++ty) {
                if (layer.getCell(tx, ty) != null) {
                    return true;
                }
            }
        }
        return false;
    }

    public TiledMapTileLayer getLayer(String layerName) throws IllegalArgumentException{
        if (layerName == null) {
            throw new IllegalArgumentException("Layer name cannot be null");
        }
        TiledMapTileLayer layer = layers.get(layerName.trim().toLowerCase());
        if (layer == null) {
            throw new IllegalArgumentException("Map does not contain layer: " + layerName);
        }
        return layer;
    }

    // --- Getters --- //
    public TiledMap getMap() {
        return map;
    }

    public float getTileWidth() {
        return tile_w;
    }

    public float getTileHeight() {
        return tile_h;
    }

    public int getLayerWidth() {
        return layer_w;
    }

    public int getLayerHeight() {
        return layer_h;
    }

    public float getWorldWidth() {
        return world_w;
    }

    public float getWorldHeight() {
        return world_h;
    }
}

