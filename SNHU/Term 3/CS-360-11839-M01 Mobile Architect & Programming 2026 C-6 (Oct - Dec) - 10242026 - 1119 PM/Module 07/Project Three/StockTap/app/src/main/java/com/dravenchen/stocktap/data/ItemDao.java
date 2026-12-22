package com.dravenchen.stocktap.data;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/** SQL for the items table. */
@Dao
public interface ItemDao {

    /** Emits the whole inventory, oldest item first, and again after every change to the table. */
    @Query("SELECT * FROM items ORDER BY id")
    LiveData<List<Item>> observeAll();

    @Nullable
    @Query("SELECT * FROM items WHERE id = :id")
    Item findById(long id);

    @Query("SELECT EXISTS(SELECT 1 FROM items WHERE sku = :sku AND id != :exceptId)")
    boolean isSkuUsedByAnother(String sku, long exceptId);

    @Insert
    long insert(Item item);

    @Update
    void update(Item item);

    @Delete
    void delete(Item item);
}
