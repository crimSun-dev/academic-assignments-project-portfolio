package com.dravenchen.stocktap.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** One login. The password itself is never stored, only a salted hash of it. */
@Entity(tableName = "users", indices = @Index(value = "username", unique = true))
public class User {

    @PrimaryKey(autoGenerate = true)
    public long id;

    /** Trimmed and lowercase, so "Draven" and "draven" are the same account. */
    @NonNull
    public String username = "";

    @NonNull
    @ColumnInfo(name = "password_hash")
    public String passwordHash = "";

    @NonNull
    public String salt = "";

    /** Epoch milliseconds. */
    @ColumnInfo(name = "created_at")
    public long createdAt;
}
