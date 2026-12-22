package com.dravenchen.stocktap.alerts;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.telephony.SmsManager;
import android.util.Log;

import androidx.core.content.ContextCompat;

import java.util.regex.Pattern;

/** The only class that talks to Android's SMS system. */
public class SmsSender {

    private static final String TAG = "SmsSender";
    /** An optional + followed by 3 to 15 digits, once spaces and punctuation are removed. */
    private static final Pattern PHONE = Pattern.compile("\\+?[0-9]{3,15}");

    private final Context context;

    public SmsSender(Context context) {
        this.context = context;
    }

    public static boolean isValidPhone(String phone) {
        return PHONE.matcher(withoutPunctuation(phone)).matches();
    }

    /** Checked before every text, because the user can take the permission back at any time. */
    public boolean hasPermission() {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Hands one text to the phone's SMS system.
     *
     * @return false if the permission is missing or this device cannot send texts
     */
    public boolean send(String phone, String message) {
        if (!hasPermission()) {
            return false;
        }
        try {
            SmsManager sms = smsManager();
            // A long item name can push the message past one SMS, so let Android split it.
            sms.sendMultipartTextMessage(
                    withoutPunctuation(phone), null, sms.divideMessage(message), null, null);
            return true;
        } catch (RuntimeException e) {
            // Devices without a phone radio throw here. The log leaves out the number and message.
            Log.w(TAG, "This device could not send a text", e);
            return false;
        }
    }

    @SuppressWarnings("deprecation") // getDefault() is the only option before Android 12
    private SmsManager smsManager() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                ? context.getSystemService(SmsManager.class)
                : SmsManager.getDefault();
    }

    private static String withoutPunctuation(String phone) {
        return phone.replaceAll("[\\s().-]", "");
    }
}
