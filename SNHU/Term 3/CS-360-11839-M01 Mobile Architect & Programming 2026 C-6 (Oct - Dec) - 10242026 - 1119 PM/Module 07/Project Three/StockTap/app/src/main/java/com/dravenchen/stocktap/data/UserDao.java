package com.dravenchen.stocktap.data;

import androidx.annotation.Nullable;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

/** SQL for the users table. */
@Dao
public interface UserDao {

    /** Throws SQLiteConstraintException if the username is already taken. */
    @Insert
    long insert(User user);

    @Nullable
    @Query("SELECT * FROM users WHERE username = :username")
    User findByUsername(String username);

    @Nullable
    @Query("SELECT username FROM users WHERE id = :id")
    String findUsername(long id);
}
