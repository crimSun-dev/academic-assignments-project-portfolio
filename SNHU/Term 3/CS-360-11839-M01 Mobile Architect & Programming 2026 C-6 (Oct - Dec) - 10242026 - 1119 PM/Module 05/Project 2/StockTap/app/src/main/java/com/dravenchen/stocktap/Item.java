package com.dravenchen.stocktap;

/** Plain data holder for one inventory row. Project Three replaces this with a Room entity. */
public class Item {
    public String name;
    public String sku;
    public int quantity;
    public int lowLevel;
    public String location;

    public Item(String name, String sku, int quantity, int lowLevel, String location) {
        this.name = name;
        this.sku = sku;
        this.quantity = quantity;
        this.lowLevel = lowLevel;
        this.location = location;
    }

    public boolean isOut() {
        return quantity <= 0;
    }

    public boolean isLow() {
        return quantity > 0 && lowLevel > 0 && quantity <= lowLevel;
    }
}
