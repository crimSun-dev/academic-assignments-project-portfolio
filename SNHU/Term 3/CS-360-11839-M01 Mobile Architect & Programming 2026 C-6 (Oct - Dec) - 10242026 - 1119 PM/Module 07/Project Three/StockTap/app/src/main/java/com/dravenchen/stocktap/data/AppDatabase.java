package com.dravenchen.stocktap.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

/**
 * The app's SQLite database. It starts empty; users fill it in. The file stays on the phone
 * between launches, so nothing is lost when the app closes.
 */
@Database(
        entities = {User.class, Item.class, AlertSettings.class},
        version = 1,
        exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static final String FILE_NAME = "stocktap.db";

    public abstract UserDao users();

    public abstract ItemDao items();

    public abstract AlertSettingsDao alertSettings();

    public static AppDatabase open(Context context) {
        return Room.databaseBuilder(context, AppDatabase.class, FILE_NAME)
                .addCallback(new NegativeCountGuard())
                .build();
    }

    /**
     * Makes SQLite itself refuse a negative count. The repository already prevents one; this is
     * the second guard. It is a trigger because Room annotations cannot declare a CHECK constraint.
     */
    public static class NegativeCountGuard extends Callback {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            for (String event : new String[] {"INSERT", "UPDATE"}) {
                db.execSQL("CREATE TRIGGER no_negative_count_on_" + event
                        + " BEFORE " + event + " ON items WHEN NEW.quantity < 0"
                        + " BEGIN SELECT RAISE(ABORT, 'quantity cannot be negative'); END");
            }
        }
    }
}
