package com.dravenchen.stocktap.data;

/** How well stocked an item is. Ordered from worst to best so levels can be compared. */
public enum StockLevel {
    OUT,
    LOW,
    IN_STOCK;

    public static StockLevel of(int quantity, int lowStockLevel) {
        if (quantity <= 0) {
            return OUT;
        }
        // A low-stock level of 0 can never match here, which is what turns the warning off.
        return quantity <= lowStockLevel ? LOW : IN_STOCK;
    }

    public boolean isWorseThan(StockLevel other) {
        return compareTo(other) < 0;
    }
}
