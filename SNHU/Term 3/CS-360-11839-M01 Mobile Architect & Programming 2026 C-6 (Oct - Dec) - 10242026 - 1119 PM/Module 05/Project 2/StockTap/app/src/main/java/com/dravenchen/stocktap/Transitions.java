package com.dravenchen.stocktap;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Build;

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
    static void closing(Activity a) {
        if (Build.VERSION.SDK_INT >= 34) {
            a.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE,
                    R.anim.slide_in_left, R.anim.slide_out_right);
        } else {
            a.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        }
    }
}
