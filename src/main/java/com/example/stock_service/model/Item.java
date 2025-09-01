package com.example.stock_service.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long itemId;
    private String itemCode;
    private String itemName;
    private int stock;

    Item(){

    }

    public Item(String itemCode, String itemName, int stock) {
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.stock = stock;
    }
}
