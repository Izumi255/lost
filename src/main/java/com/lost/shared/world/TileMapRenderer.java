package com.lost.shared.world;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class TileMapRenderer {

    // Scale mapping
    public static final int TILE_SIZE = 64; // Visual size on screen
    public static final int TILESET_SRC_SIZE = 32; // Native resolution of the tilesheet
    public static final int TILESET_COLS = 16; // WOODS tileset is 16 columns wide (512px / 32px)

    public void render(GraphicsContext gc, int[][] layer, Image tileset, double camX, double camY, double screenW,
            double screenH) {
        if (layer == null || tileset == null)
            return;

        int mapRows = layer.length;
        if (mapRows == 0)
            return;
        int mapCols = layer[0].length;

        // Frustum culling limits
        int r0 = Math.max(0, (int) (camY / TILE_SIZE));
        int c0 = Math.max(0, (int) (camX / TILE_SIZE));
        int r1 = Math.min(r0 + (int) (screenH / TILE_SIZE) + 2, mapRows);
        int c1 = Math.min(c0 + (int) (screenW / TILE_SIZE) + 2, mapCols);

        int tilesDrawn = 0;
        for (int r = r0; r < r1; r++) {
            for (int c = c0; c < c1; c++) {
                int id = layer[r][c];
                if (id == 0)
                    continue; // Empty tile

                double dstX = c * TILE_SIZE - camX;
                double dstY = r * TILE_SIZE - camY;

                // 1-based to 0-based indexing
                int idx = id - 1;
                int srcCol = idx % TILESET_COLS;
                int srcRow = idx / TILESET_COLS;

                gc.drawImage(tileset,
                        srcCol * TILESET_SRC_SIZE, srcRow * TILESET_SRC_SIZE, TILESET_SRC_SIZE, TILESET_SRC_SIZE,
                        dstX, dstY, TILE_SIZE, TILE_SIZE);
                tilesDrawn++;
            }
        }
        
        // Debug output (only once per second)
        if (tilesDrawn > 0 && System.currentTimeMillis() % 1000 < 16) {
            System.out.println("Rendered " + tilesDrawn + " tiles");
        }
    }
}
