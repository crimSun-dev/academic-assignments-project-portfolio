package com.dravenchen.stocktap;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.telephony.SmsManager;

import androidx.core.content.ContextCompat;

/**
 * Stores the alert settings and sends the stock texts.
 * If the user has not turned an alert on, has not given a number, or has not allowed SMS,
 * nothing is sent and the app keeps working.
 */
final class SmsAlerts {
    private static final String PREFS = "alert_settings";
    private static final String KEY_ON = "sms_on";
    private static final String KEY_LOW_ON = "sms_low_on";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_INTRO_SHOWN = "intro_shown";

    private SmsAlerts() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static void save(Context c, boolean outOn, boolean lowOn, String phone) {
        prefs(c).edit()
                .putBoolean(KEY_ON, outOn)
                .putBoolean(KEY_LOW_ON, lowOn)
                .putString(KEY_PHONE, phone.trim())
                .apply();
    }

    static boolean isOn(Context c) {
        return prefs(c).getBoolean(KEY_ON, false);
    }

    static boolean isLowOn(Context c) {
        return prefs(c).getBoolean(KEY_LOW_ON, false);
    }

    static String phone(Context c) {
        return prefs(c).getString(KEY_PHONE, "");
    }

    /** True the first time it is called on this device, false after that. */
    static boolean firstLogin(Context c) {
        if (prefs(c).getBoolean(KEY_INTRO_SHOWN, false)) {
            return false;
        }
        prefs(c).edit().putBoolean(KEY_INTRO_SHOWN, true).apply();
        return true;
    }

    static boolean hasPermission(Context c) {
        return ContextCompat.checkSelfPermission(c, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED;
    }

    /** Sends one text for one item that just reached zero. Returns true only if a text was sent. */
    static boolean sendOutOfStock(Context c, String itemName) {
        if (!isOn(c)) {
            return false;
        }
        return sendIfAllowed(c, c.getString(R.string.alert_out_msg, itemName));
    }

    /** Sends one text for one item that just dropped to its low-stock level. */
    static boolean sendLowStock(Context c, String itemName, int left) {
        if (!isLowOn(c)) {
            return false;
        }
        return sendIfAllowed(c, c.getString(R.string.alert_low_msg, itemName, left));
    }

    private static boolean sendIfAllowed(Context c, String message) {
        String phone = phone(c);
        if (phone.isEmpty() || !hasPermission(c)) {
            return false;
        }
        return send(c, phone, message);
    }

    /** Sends any text. Callers must have checked the SMS permission first. */
    @SuppressWarnings("deprecation") // getDefault() is only used below Android 12
    static boolean send(Context c, String phone, String message) {
        if (!hasPermission(c)) {
            return false;
        }
        try {
            SmsManager sms = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                    ? c.getSystemService(SmsManager.class)
                    : SmsManager.getDefault();
            sms.sendTextMessage(phone, null, message, null, null);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
}
