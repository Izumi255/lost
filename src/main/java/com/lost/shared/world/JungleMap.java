package com.lost.shared.world;

import java.io.Serializable;
import java.util.List;

public class JungleMap implements Serializable {
    private static final long serialVersionUID = 5L;

    private int width;
    private int height;
    private TileType[][] grid;
    private List<int[][]> tmxLayers;
    private List<TmxMapLoader.TmxObject> tmxObjects;
    private int spawnX, spawnY;
    private int cockpitX, cockpitY;

    // 1. Procedural generation constructor
    public JungleMap() {
        this(100, 20);
    }

    public JungleMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = JungleLevelBuilder.generateLevel(width, height);

        int floorY = Math.max(0, height - 2);
        this.spawnX = 2;
        this.spawnY = Math.max(0, floorY - 1);
        this.cockpitX = Math.max(0, width - 4);
        this.cockpitY = Math.max(0, floorY - 1);
        if (cockpitX >= 0 && cockpitY >= 0 && cockpitX < width && cockpitY < height) {
            this.grid[cockpitX][cockpitY] = TileType.COCKPIT_WRECKAGE;
        }
    }

    // 2. TMX Loading constructor
    public JungleMap(String tmxPath) {
        List<int[][]> layers = TileMapLoader.loadTMX(tmxPath);
        if (layers != null && !layers.isEmpty()) {
            this.tmxLayers = layers;
            this.tmxObjects = new java.util.ArrayList<>(); // No objects in new format

            int[][] baseGrid = tmxLayers.get(0);
            this.height = baseGrid.length;
            this.width = baseGrid[0].length;
            this.grid = new TileType[width][height];

            // Map IDs to TileTypes for physics
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    boolean isSolid = false;
                    for (int[][] layer : tmxLayers) {
                        int id = layer[y][x];
                        // Any drawn tile (id > 0) in the custom tileset is treated as solid ground
                        if (id > 0) {
                            isSolid = true;
                            break;
                        }
                    }
                    if (isSolid) {
                        grid[x][y] = TileType.GROUND;
                    }
                }
            }

            // Determine spawn: scan column 2 from top to find first solid tile, spawn one
            // above it
            this.spawnX = 2;
            this.spawnY = height - 5; // fallback
            for (int sy = 0; sy < height; sy++) {
                if (isSolid(2, sy)) {
                    this.spawnY = Math.max(0, sy - 1);
                    break;
                }
            }
            // Cockpit: scan last column from top similarly
            this.cockpitX = width - 4;
            this.cockpitY = height - 5; // fallback
            for (int sy = 0; sy < height; sy++) {
                if (isSolid(width - 4, sy)) {
                    this.cockpitY = Math.max(0, sy - 1);
                    break;
                }
            }
            if (tmxPath != null && tmxPath.contains("level1.tmx")) {
                if (cockpitX >= 0 && cockpitY >= 0 && cockpitX < width && cockpitY < height) {
                    this.grid[cockpitX][cockpitY] = TileType.COCKPIT_WRECKAGE;
                }
            }

            // Programmatically scatter spikes on each level to add challenge
            if (tmxPath != null) {
                if (tmxPath.contains("level1.tmx")) {
                    placeSpikes(15, 18);
                    placeSpikes(25, 27);
                    placeSpikes(35, 37);
                } else if (tmxPath.contains("level2.tmx")) {
                    placeSpikes(12, 14);
                    placeSpikes(22, 24);
                    placeSpikes(32, 34);
                } else if (tmxPath.contains("level3.tmx")) {
                    placeSpikes(18, 21);
                    placeSpikes(30, 33);
                    placeSpikes(42, 45);
                }
            }
        } else {
            // Error fallback
            this.width = 30;
            this.height = 20;
            this.grid = new TileType[width][height];
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getSpawnX() {
        return spawnX;
    }

    public int getSpawnY() {
        return spawnY;
    }

    public int getCockpitX() {
        return cockpitX;
    }

    public int getCockpitY() {
        return cockpitY;
    }

    public TileType getTile(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height)
            return TileType.JUNGLE_TREE;
        return grid[x][y];
    }

    public void setTile(int x, int y, TileType t) {
        if (x < 0 || x >= width || y < 0 || y >= height)
            return;
        grid[x][y] = t;
    }

    public boolean isSolid(int x, int y) {
        TileType t = getTile(x, y);
        return t == TileType.GROUND || t == TileType.FLOATING_PLATFORM || t == TileType.COCKPIT_WRECKAGE;
    }

    public boolean isHazard(int x, int y) {
        return getTile(x, y) == TileType.SPIKES;
    }

    // --- TMX Specific ---
    public boolean isTmx() {
        return tmxLayers != null && !tmxLayers.isEmpty();
    }

    public List<int[][]> getTmxLayers() {
        return tmxLayers;
    }

    public List<TmxMapLoader.TmxObject> getTmxObjects() {
        return tmxObjects;
    }

    private void placeSpikes(int startX, int endX) {
        if (startX < 0 || endX >= width) return;
        for (int x = startX; x <= endX; x++) {
            for (int y = 1; y < height; y++) {
                if (isSolid(x, y) && !isSolid(x, y - 1) && getTile(x, y) == TileType.GROUND) {
                    this.grid[x][y - 1] = TileType.SPIKES;
                    break;
                }
            }
        }
    }
}
