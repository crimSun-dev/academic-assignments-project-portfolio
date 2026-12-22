package com.dravenchen.stocktap.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Objects;

/** One row of the inventory, shown as one card on the grid. */
@Entity(
        tableName = "items",
        indices = {@Index(value = "sku", unique = true), @Index("updated_by")},
        foreignKeys = @ForeignKey(
                entity = User.class,
                parentColumns = "id",
                childColumns = "updated_by",
                onDelete = ForeignKey.SET_NULL))
public class Item {

    /** Largest count the form and the plus button allow (six digits). */
    public static final int MAX_QUANTITY = 999_999;

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String name = "";

    /** Optional. Saved as null when blank, because a UNIQUE column allows many nulls but only one "". */
    @Nullable
    public String sku;

    public int quantity;

    /** The count at which the item becomes LOW. 0 means no low-stock warning. */
    @ColumnInfo(name = "low_stock_level", defaultValue = "0")
    public int lowStockLevel;

    @NonNull
    public String location = "";

    /** The user who last changed this item, or null if that account no longer exists. */
    @Nullable
    @ColumnInfo(name = "updated_by")
    public Long updatedBy;

    /** Epoch milliseconds. */
    @ColumnInfo(name = "updated_at")
    public long updatedAt;

    public StockLevel stockLevel() {
        return StockLevel.of(quantity, lowStockLevel);
    }

    /** True if a card showing this item would look the same as a card showing {@code other}. */
    public boolean looksLike(Item other) {
        return quantity == other.quantity
                && lowStockLevel == other.lowStockLevel
                && name.equals(other.name)
                && location.equals(other.location)
                && Objects.equals(sku, other.sku);
    }
}
