package com.lost.client.controller;

import com.lost.shared.world.GameMap;
import com.lost.shared.world.TileType;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;

public class GameViewController {

    @FXML
    private Canvas gameCanvas;

    @FXML
    private StackPane gameContainer;

    private static final int TILE_SIZE = 32;
    private GameMap gameMap;

    private javafx.scene.image.Image waterImage;
    private javafx.scene.image.Image sandImage;
    private javafx.scene.image.Image grassImage;
    private javafx.scene.image.Image forestImage;
    private javafx.scene.image.Image mountainImage;

    @FXML
    public void initialize() {
        try {
            // Load images (jpg) - FIXED: Swapped water/sand
            waterImage = new javafx.scene.image.Image(getClass().getResourceAsStream("/images/water.jpg"));
            sandImage = new javafx.scene.image.Image(getClass().getResourceAsStream("/images/sand.jpg"));
            // grassImage is missing, reuse forest or leave null
            forestImage = new javafx.scene.image.Image(getClass().getResourceAsStream("/images/forest.jpg"));
            mountainImage = new javafx.scene.image.Image(getClass().getResourceAsStream("/images/mountain.jpg"));
        } catch (Exception e) {
            System.out.println("Could not load images: " + e.getMessage());
        }
        // Resize canvas to fit window
        gameContainer.widthProperty().addListener((obs, oldVal, newVal) -> {
            gameCanvas.setWidth(newVal.doubleValue());
            render();
        });
        gameContainer.heightProperty().addListener((obs, oldVal, newVal) -> {
            gameCanvas.setHeight(newVal.doubleValue());
            render();
        });

        gameCanvas.setFocusTraversable(true);
        gameCanvas.setOnKeyPressed(this::handleInput);
    }

    public void setGameMap(GameMap map) {
        this.gameMap = map;
        render();
    }

    private void handleInput(KeyEvent event) {
        // Send move commands to server
        switch (event.getCode()) {
            case W:
                System.out.println("MOVE UP");
                break;
            case A:
                System.out.println("MOVE LEFT");
                break;
            case S:
                System.out.println("MOVE DOWN");
                break;
            case D:
                System.out.println("MOVE RIGHT");
                break;
            default:
                break;
        }
    }

    private void render() {
        GraphicsContext gc = gameCanvas.getGraphicsContext2D();
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, gameCanvas.getWidth(), gameCanvas.getHeight());

        if (gameMap == null)
            return;

        // Simple rendering loop
        // Center the map or render what's visible? For now, render all centered.

        // Calculate offsets to center map
        double offsetX = (gameCanvas.getWidth() - gameMap.getWidth() * TILE_SIZE) / 2;
        double offsetY = (gameCanvas.getHeight() - gameMap.getHeight() * TILE_SIZE) / 2;

        for (int x = 0; x < gameMap.getWidth(); x++) {
            for (int y = 0; y < gameMap.getHeight(); y++) {
                TileType tile = gameMap.getTile(x, y);
                double drawX = offsetX + x * TILE_SIZE;
                double drawY = offsetY + y * TILE_SIZE;

                switch (tile) {
                    case WATER:
                        drawTile(gc, waterImage, drawX, drawY, Color.BLUE);
                        break;
                    case SAND:
                        drawTile(gc, sandImage, drawX, drawY, Color.SANDYBROWN);
                        break;
                    case GRASS:
                        drawTile(gc, grassImage, drawX, drawY, Color.GREEN);
                        break;
                    case FOREST:
                        drawTile(gc, forestImage, drawX, drawY, Color.DARKGREEN);
                        break;
                    case MOUNTAIN:
                        drawTile(gc, mountainImage, drawX, drawY, Color.GRAY);
                        break;
                    case BUNKER_WALL:
                        drawTile(gc, null, drawX, drawY, Color.DARKGRAY);
                        break;
                    case BUNKER_FLOOR:
                        drawTile(gc, null, drawX, drawY, Color.LIGHTGRAY);
                        break;
                    case BUNKER_DOOR:
                        drawTile(gc, null, drawX, drawY, Color.SADDLEBROWN);
                        break;
                    case JUNGLE_DIRT:
                        drawTile(gc, null, drawX, drawY, Color.SADDLEBROWN);
                        break;
                    case JUNGLE_TREE:
                        drawTile(gc, null, drawX, drawY, Color.DARKGREEN);
                        break;
                    case JUNGLE_ROCK:
                        drawTile(gc, null, drawX, drawY, Color.GRAY);
                        break;
                    case COCKPIT_WRECKAGE:
                        drawTile(gc, null, drawX, drawY, Color.SILVER);
                        break;
                }
            }
        }
    }

    private void drawTile(GraphicsContext gc, javafx.scene.image.Image img, double x, double y, Color fallbackColor) {
        if (img != null && !img.isError()) {
            // Assume 3x3 sprite sheet, pick top-left
            double sw = img.getWidth() / 3;
            double sh = img.getHeight() / 3;
            // Ensure we don't grab 0 size
            if (sw < 1)
                sw = img.getWidth();
            if (sh < 1)
                sh = img.getHeight();

            gc.drawImage(img, 0, 0, sw, sh, x, y, TILE_SIZE, TILE_SIZE);
        } else {
            gc.setFill(fallbackColor);
            gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        }
    }
}
