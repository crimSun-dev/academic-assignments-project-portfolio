package com.dravenchen.stocktap.data;

import androidx.annotation.Nullable;
import androidx.room.Dao;
import androidx.room.Query;
import androidx.room.Upsert;

/** SQL for the alert_settings table. */
@Dao
public interface AlertSettingsDao {

    @Nullable
    @Query("SELECT * FROM alert_settings WHERE user_id = :userId")
    AlertSettings findByUser(long userId);

    @Upsert
    void save(AlertSettings settings);
}
