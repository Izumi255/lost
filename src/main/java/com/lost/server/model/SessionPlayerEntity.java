package com.lost.server.model;

import java.time.LocalDateTime;

public class SessionPlayerEntity {

    private Long id;

    private Long sessionId;

    private Long playerId;

    private double positionX;

    private double positionY;

    private int health = 100;

    private boolean isAlive = true;

    private int direction = 1;

    private String animationState = "IDLE";

    private LocalDateTime joinedAt = LocalDateTime.now();

    public SessionPlayerEntity() {}

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public Long getPlayerId() { return playerId; }
    public void setPlayerId(Long playerId) { this.playerId = playerId; }

    public double getPositionX() { return positionX; }
    public void setPositionX(double positionX) { this.positionX = positionX; }

    public double getPositionY() { return positionY; }
    public void setPositionY(double positionY) { this.positionY = positionY; }

    public int getHealth() { return health; }
    public void setHealth(int health) { this.health = health; }

    public boolean isAlive() { return isAlive; }
    public void setAlive(boolean alive) { isAlive = alive; }

    public int getDirection() { return direction; }
    public void setDirection(int direction) { this.direction = direction; }

    public String getAnimationState() { return animationState; }
    public void setAnimationState(String animationState) { this.animationState = animationState; }

    public LocalDateTime getJoinedAt() { return joinedAt; }
    public void setJoinedAt(LocalDateTime joinedAt) { this.joinedAt = joinedAt; }
}

