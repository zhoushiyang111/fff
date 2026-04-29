package com.example.fruitmanagement.model;

import java.time.LocalDateTime;

public class StockChangeRecord {
    private Long id;
    private Long fruitId;
    private String fruitName;
    private String changeType;
    private Integer quantity;
    private Integer previousStock;
    private Integer newStock;
    private String description;
    private LocalDateTime changeTime;

    public StockChangeRecord() {
    }

    public StockChangeRecord(Long id, Long fruitId, String fruitName, String changeType, 
                              Integer quantity, Integer previousStock, Integer newStock, 
                              String description) {
        this.id = id;
        this.fruitId = fruitId;
        this.fruitName = fruitName;
        this.changeType = changeType;
        this.quantity = quantity;
        this.previousStock = previousStock;
        this.newStock = newStock;
        this.description = description;
        this.changeTime = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFruitId() {
        return fruitId;
    }

    public void setFruitId(Long fruitId) {
        this.fruitId = fruitId;
    }

    public String getFruitName() {
        return fruitName;
    }

    public void setFruitName(String fruitName) {
        this.fruitName = fruitName;
    }

    public String getChangeType() {
        return changeType;
    }

    public void setChangeType(String changeType) {
        this.changeType = changeType;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getPreviousStock() {
        return previousStock;
    }

    public void setPreviousStock(Integer previousStock) {
        this.previousStock = previousStock;
    }

    public Integer getNewStock() {
        return newStock;
    }

    public void setNewStock(Integer newStock) {
        this.newStock = newStock;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getChangeTime() {
        return changeTime;
    }

    public void setChangeTime(LocalDateTime changeTime) {
        this.changeTime = changeTime;
    }
}
