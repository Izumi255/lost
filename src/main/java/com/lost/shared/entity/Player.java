package com.lost.shared.entity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Player implements Serializable {
    private static final long serialVersionUID = 2L;
    private int id;
    // Position in pixels
    private double x;
    private double y;
    // Velocity in pixels/sec
    private double vx;
    private double vy;
    private boolean isGrounded = false;
    private List<String> inventory = new ArrayList<>();
    private double spawnX, spawnY;

    // Health system
    private int health = 100;
    private int maxHealth = 100;
    private transient double damageCooldown = 0; // seconds of invincibility after hit
    private static final double DAMAGE_COOLDOWN_TIME = 1.0; // 1 second invincibility

    public Player(int id, double x, double y) {
        this.id = id;
        this.spawnX = 150.0;
        this.spawnY = 300.0;
        if (x <= 0 && y <= 0) {
            this.x = this.spawnX;
            this.y = this.spawnY;
        } else {
            this.x = x;
            this.y = y;
        }
    }

    public int getId() {
        return id;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getVx() {
        return vx;
    }

    public void setVx(double vx) {
        this.vx = vx;
    }

    public double getVy() {
        return vy;
    }

    public void setVy(double vy) {
        this.vy = vy;
    }

    public boolean isGrounded() {
        return isGrounded;
    }

    public void setGrounded(boolean grounded) {
        isGrounded = grounded;
        if (grounded) {
            this.vy = 0;
        }
    }

    // --- Health system ---
    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public boolean isAlive() {
        return health > 0;
    }

    public boolean isInvincible() {
        return damageCooldown > 0;
    }

    public void updateCooldown(double dt) {
        if (damageCooldown > 0) {
            damageCooldown -= dt;
        }
    }

    private boolean godMode = false;

    public boolean isGodMode() {
        return godMode;
    }

    public void setGodMode(boolean godMode) {
        this.godMode = godMode;
    }

    /**
     * Наносить шкоду гравцеві. Повертає true якщо шкода була нанесена.
     */
    public boolean takeDamage(int amount) {
        if (godMode)
            return false;
        if (damageCooldown > 0 || health <= 0)
            return false;
        health = Math.max(0, health - amount);
        damageCooldown = DAMAGE_COOLDOWN_TIME;
        return true;
    }

    public void heal(int amount) {
        health = Math.min(maxHealth, health + amount);
    }

    public void resetToSpawn() {
        this.x = spawnX;
        this.y = spawnY;
        this.vx = 0;
        this.vy = 0;
        this.isGrounded = false;
    }

    public void fullReset() {
        resetToSpawn();
        this.health = maxHealth;
        this.damageCooldown = 0;
    }

    public void setSpawnPosition(double x, double y) {
        this.spawnX = x;
        this.spawnY = y;
    }

    public void addItem(String item) {
        inventory.add(item);
    }

    public boolean hasItem(String item) {
        return inventory.contains(item);
    }

    public List<String> getInventory() {
        return inventory;
    }
}
