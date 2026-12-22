package com.dravenchen.stocktap.data;

/** An item that was just updated, together with the stock level it had before the update. */
public class StockChange {

    public final Item item;
    public final StockLevel before;

    public StockChange(Item item, StockLevel before) {
        this.item = item;
        this.before = before;
    }

    /**
     * True only when the item crossed into a worse level. Checking for the crossing, not for
     * "the count is 0", is what limits each stockout to a single text.
     */
    public boolean needsAlert() {
        return item.stockLevel().isWorseThan(before);
    }
}
