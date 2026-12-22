package com.dravenchen.stocktap.auth;

import android.content.Context;
import android.content.SharedPreferences;

/** Remembers who is logged in on this phone, so the next launch goes straight to the grid. */
public class SessionManager {

    private static final String FILE_NAME = "session";
    private static final String KEY_USER_ID = "user_id";
    private static final long NOBODY = -1;

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE);
    }

    public void start(long userId) {
        prefs.edit().putLong(KEY_USER_ID, userId).apply();
    }

    public void end() {
        prefs.edit().remove(KEY_USER_ID).apply();
    }

    public boolean isLoggedIn() {
        return userId() != NOBODY;
    }

    public long userId() {
        return prefs.getLong(KEY_USER_ID, NOBODY);
    }
}
