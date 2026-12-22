package com.dravenchen.stocktap.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

/** One user's text-alert choices. A user with no row has never opened the Alert Settings screen. */
@Entity(
        tableName = "alert_settings",
        foreignKeys = @ForeignKey(
                entity = User.class,
                parentColumns = "id",
                childColumns = "user_id",
                onDelete = ForeignKey.CASCADE))
public class AlertSettings {

    @PrimaryKey
    @ColumnInfo(name = "user_id")
    public long userId;

    @ColumnInfo(name = "out_of_stock_on")
    public boolean outOfStockOn;

    @ColumnInfo(name = "low_stock_on")
    public boolean lowStockOn;

    @NonNull
    public String phone = "";

    /** True if the user asked to be texted when an item reaches this level. */
    public boolean wantsAlertFor(StockLevel level) {
        return (level == StockLevel.OUT && outOfStockOn)
                || (level == StockLevel.LOW && lowStockOn);
    }
}
