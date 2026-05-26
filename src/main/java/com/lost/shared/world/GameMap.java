package com.lost.shared.world;

import java.io.Serializable;
import java.util.Random;

public class GameMap implements Serializable {
    private static final long serialVersionUID = 1L;
    private int width;
    private int height;
    private TileType[][] grid;

    public GameMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new TileType[width][height];
        generateIsland();
    }

    private void generateIsland() {
        Random random = new Random();

        // Step 1: Fill with water
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                grid[x][y] = TileType.WATER;
            }
        }

        // Step 2: Create solid island base (larger, clearer shape)
        int centerX = width / 2;
        int centerY = height / 2;
        int islandRadius = Math.min(width, height) / 2 - 10;

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int dx = x - centerX;
                int dy = y - centerY;
                double distance = Math.sqrt(dx * dx + dy * dy);

                if (distance < islandRadius) {
                    // Create beach ring
                    if (distance > islandRadius - 5) {
                        grid[x][y] = TileType.SAND;
                    } else {
                        grid[x][y] = TileType.GRASS;
                    }
                }
            }
        }

        // Step 3: Add defined forest zones (4 corners of island)
        addForestZone(centerX - 20, centerY - 20, 12, 12);
        addForestZone(centerX + 8, centerY - 20, 12, 12);
        addForestZone(centerX - 20, centerY + 8, 12, 12);
        addForestZone(centerX + 8, centerY + 8, 12, 12);

        // Step 4: Add mountain area (center-top)
        addMountainZone(centerX - 8, centerY - 25, 16, 10);

        // Step 5: Create bunker complex (center)
        createBunkerComplex(centerX - 10, centerY - 5);

        // Step 6: Add paths/roads (sand paths connecting areas)
        addPath(centerX, centerY - 25, centerX, centerY + 25); // Vertical
        addPath(centerX - 25, centerY, centerX + 25, centerY); // Horizontal
    }

    private void addForestZone(int startX, int startY, int width, int height) {
        for (int x = startX; x < startX + width; x++) {
            for (int y = startY; y < startY + height; y++) {
                if (x >= 0 && x < this.width && y >= 0 && y < this.height) {
                    if (grid[x][y] == TileType.GRASS) {
                        grid[x][y] = TileType.FOREST;
                    }
                }
            }
        }
    }

    private void addMountainZone(int startX, int startY, int width, int height) {
        for (int x = startX; x < startX + width; x++) {
            for (int y = startY; y < startY + height; y++) {
                if (x >= 0 && x < this.width && y >= 0 && y < this.height) {
                    if (grid[x][y] == TileType.GRASS) {
                        grid[x][y] = TileType.MOUNTAIN;
                    }
                }
            }
        }
    }

    private void createBunkerComplex(int startX, int startY) {
        int bunkerWidth = 20;
        int bunkerHeight = 10;

        // Main bunker building
        for (int x = startX; x < startX + bunkerWidth; x++) {
            for (int y = startY; y < startY + bunkerHeight; y++) {
                if (x >= 0 && x < this.width && y >= 0 && y < this.height) {
                    // Outer walls
                    if (x == startX || x == startX + bunkerWidth - 1 ||
                            y == startY || y == startY + bunkerHeight - 1) {
                        grid[x][y] = TileType.BUNKER_WALL;
                    } else {
                        grid[x][y] = TileType.BUNKER_FLOOR;
                    }
                }
            }
        }

        // Add entrance doors
        int doorY = startY + bunkerHeight - 1;
        int doorX1 = startX + bunkerWidth / 2 - 1;
        int doorX2 = startX + bunkerWidth / 2;

        if (doorX1 >= 0 && doorX1 < this.width && doorY >= 0 && doorY < this.height) {
            grid[doorX1][doorY] = TileType.BUNKER_DOOR;
        }
        if (doorX2 >= 0 && doorX2 < this.width && doorY >= 0 && doorY < this.height) {
            grid[doorX2][doorY] = TileType.BUNKER_DOOR;
        }

        // Clear area around bunker
        for (int x = startX - 2; x < startX + bunkerWidth + 2; x++) {
            for (int y = startY - 2; y < startY + bunkerHeight + 2; y++) {
                if (x >= 0 && x < this.width && y >= 0 && y < this.height) {
                    if (grid[x][y] == TileType.FOREST || grid[x][y] == TileType.MOUNTAIN) {
                        grid[x][y] = TileType.GRASS;
                    }
                }
            }
        }
    }

    private void addPath(int x1, int y1, int x2, int y2) {
        // Draw sand path (2 tiles wide)
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));

        for (int i = 0; i <= steps; i++) {
            double t = steps > 0 ? (double) i / steps : 0;
            int x = (int) (x1 + t * (x2 - x1));
            int y = (int) (y1 + t * (y2 - y1));

            // Make path 2-3 tiles wide
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    int px = x + dx;
                    int py = y + dy;

                    if (px >= 0 && px < width && py >= 0 && py < height) {
                        if (grid[px][py] == TileType.GRASS) {
                            grid[px][py] = TileType.SAND;
                        }
                    }
                }
            }
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public TileType getTile(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return TileType.WATER;
        }
        return grid[x][y];
    }
}
