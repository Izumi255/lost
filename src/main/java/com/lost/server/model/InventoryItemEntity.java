package com.lost.server.model;


public class InventoryItemEntity {

    private Long id;

    private Long playerId;

    private String itemType;

    private String itemName;

    private int quantity = 1;

    private int value;

    public InventoryItemEntity() {}

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPlayerId() { return playerId; }
    public void setPlayerId(Long playerId) { this.playerId = playerId; }

    public String getItemType() { return itemType; }
    public void setItemType(String itemType) { this.itemType = itemType; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getValue() { return value; }
    public void setValue(int value) { this.value = value; }
}

