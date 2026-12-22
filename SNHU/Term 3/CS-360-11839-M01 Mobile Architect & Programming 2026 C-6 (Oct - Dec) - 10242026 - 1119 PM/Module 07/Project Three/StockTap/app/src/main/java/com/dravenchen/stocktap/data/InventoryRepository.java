package com.dravenchen.stocktap.data;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import java.util.List;

/**
 * The rules for changing the inventory. Except for {@link #observeItems()}, every method reads or
 * writes the database directly, so call them from a background thread.
 */
public class InventoryRepository {

    /** Told about every saved stock change, so alerts stay out of the database code. */
    public interface StockChangeListener {
        void onStockChanged(StockChange change, long userId);
    }

    /** Pass this as the item id to add a new item. Room replaces it with a generated id. */
    public static final long NEW_ITEM_ID = 0;

    private final AppDatabase db;
    private final StockChangeListener listener;

    public InventoryRepository(AppDatabase db, StockChangeListener listener) {
        this.db = db;
        this.listener = listener;
    }

    public LiveData<List<Item>> observeItems() {
        return db.items().observeAll();
    }

    @Nullable
    public Item findItem(long itemId) {
        return db.items().findById(itemId);
    }

    /** The username of whoever last changed the item, or null if unknown. */
    @Nullable
    public String findLastEditor(Item item) {
        return item.updatedBy == null ? null : db.users().findUsername(item.updatedBy);
    }

    /** Adds {@code delta} to the count, keeping it between 0 and {@link Item#MAX_QUANTITY}. */
    public void adjustQuantity(long itemId, int delta, long userId) {
        // Reading and writing in one transaction means two quick taps cannot overwrite each other.
        StockChange change = db.runInTransaction(() -> {
            Item item = db.items().findById(itemId);
            if (item == null) {
                return null;
            }
            StockLevel before = item.stockLevel();
            item.quantity = Math.max(0, Math.min(Item.MAX_QUANTITY, item.quantity + delta));
            stampAndUpdate(item, userId);
            return new StockChange(item, before);
        });
        if (change != null) {
            listener.onStockChanged(change, userId);
        }
    }

    /**
     * Adds or updates an item from the form.
     *
     * @return false if another item already uses the SKU, in which case nothing is saved
     */
    public boolean save(long itemId, ItemForm form, long userId) {
        Item existing = db.items().findById(itemId);
        Item item = existing == null ? new Item() : existing;
        StockLevel before = item.stockLevel();

        form.copyTo(item);
        if (item.sku != null && db.items().isSkuUsedByAnother(item.sku, item.id)) {
            return false;
        }
        if (existing == null) {
            stamp(item, userId);
            db.items().insert(item);
        } else {
            stampAndUpdate(item, userId);
            listener.onStockChanged(new StockChange(item, before), userId);
        }
        return true;
    }

    public void delete(Item item) {
        db.items().delete(item);
    }

    /**
     * Puts a deleted item back with its original id.
     *
     * @return false if its SKU was given to another item in the meantime
     */
    public boolean restore(Item item) {
        if (item.sku != null && db.items().isSkuUsedByAnother(item.sku, item.id)) {
            return false;
        }
        db.items().insert(item);
        return true;
    }

    private void stampAndUpdate(Item item, long userId) {
        stamp(item, userId);
        db.items().update(item);
    }

    /** Records who changed the item and when. */
    private static void stamp(Item item, long userId) {
        item.updatedBy = userId;
        item.updatedAt = System.currentTimeMillis();
    }
}
