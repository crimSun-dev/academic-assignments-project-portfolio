package com.dravenchen.stocktap.data;

import java.util.Locale;

/** The text typed into the Add / Edit Item screen, cleaned up and converted for the database. */
public class ItemForm {

    private static final int NOT_A_COUNT = -1;

    private final String name;
    private final String sku;
    private final int quantity;
    private final int lowStockLevel;
    private final String location;

    public ItemForm(String name, String sku, String quantity, String lowStockLevel, String location) {
        this.name = name.trim();
        this.sku = sku.trim().toUpperCase(Locale.ROOT);
        this.quantity = parseCount(quantity);
        // Blank is allowed here: it means "no low-stock warning".
        this.lowStockLevel = lowStockLevel.trim().isEmpty() ? 0 : parseCount(lowStockLevel);
        this.location = location.trim();
    }

    /** True when the required fields are filled in and both numbers are usable. */
    public boolean isValid() {
        return !name.isEmpty() && quantity != NOT_A_COUNT && lowStockLevel != NOT_A_COUNT;
    }

    void copyTo(Item item) {
        item.name = name;
        item.sku = sku.isEmpty() ? null : sku;
        item.quantity = quantity;
        item.lowStockLevel = lowStockLevel;
        item.location = location;
    }

    private static int parseCount(String text) {
        try {
            int count = Integer.parseInt(text.trim());
            return count >= 0 && count <= Item.MAX_QUANTITY ? count : NOT_A_COUNT;
        } catch (NumberFormatException e) {
            return NOT_A_COUNT;
        }
    }
}
