package com.dravenchen.stocktap.ui;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Build;

import com.dravenchen.stocktap.R;

/**
 * One slide transition used everywhere: new screens slide in from the right,
 * and going back slides out to the right.
 */
final class Transitions {
    private Transitions() {}

    /** Opens a screen that slides in from the right. */
    static void forward(Activity from, Intent to) {
        from.startActivity(to, ActivityOptions
                .makeCustomAnimation(from, R.anim.slide_in_right, R.anim.slide_out_left).toBundle());
    }

    /** Opens a screen that slides in from the left (used for logging out). */
    static void backward(Activity from, Intent to) {
        from.startActivity(to, ActivityOptions
                .makeCustomAnimation(from, R.anim.slide_in_left, R.anim.slide_out_right).toBundle());
    }

    /** Call just before finish() so this screen slides out to the right. */
    @SuppressWarnings("deprecation") // the pre-Android 14 fallback has no non-deprecated form
    static void closing(Activity activity) {
        if (Build.VERSION.SDK_INT >= 34) {
            activity.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE,
                    R.anim.slide_in_left, R.anim.slide_out_right);
        } else {
            activity.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        }
    }
}
