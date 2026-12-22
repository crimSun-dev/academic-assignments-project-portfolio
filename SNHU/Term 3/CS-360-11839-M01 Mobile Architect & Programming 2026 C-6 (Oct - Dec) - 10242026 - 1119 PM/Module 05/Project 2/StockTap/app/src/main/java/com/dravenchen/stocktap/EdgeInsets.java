package com.dravenchen.stocktap;

import android.app.Activity;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

/**
 * Keeps content clear of the status bar, navigation bar and on-screen keyboard
 * when the window draws edge to edge (the default on Android 15 and newer).
 */
final class EdgeInsets {
    private EdgeInsets() {}

    private static final int BARS_AND_KEYBOARD =
            WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime();

    /** Grows the toolbar to include the status bar height and pads the bottom for the nav bar and keyboard. */
    static void apply(Activity a, View root, View toolbar) {
        lightIcons(a);
        int bar = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 56,
                root.getResources().getDisplayMetrics());
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
            Insets top = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets b = windowInsets.getInsets(BARS_AND_KEYBOARD);
            if (toolbar != null) {
                toolbar.setPadding(toolbar.getPaddingLeft(), top.top, toolbar.getPaddingRight(), 0);
                ViewGroup.LayoutParams lp = toolbar.getLayoutParams();
                lp.height = bar + top.top;
                toolbar.setLayoutParams(lp);
            }
            v.setPadding(b.left, 0, b.right, b.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    /** Login has no toolbar: pad the whole screen. */
    static void applyFull(Activity a, View root) {
        lightIcons(a);
        a.getWindow().getDecorView().setBackgroundColor(ContextCompat.getColor(a, R.color.brand));
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
            Insets top = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets b = windowInsets.getInsets(BARS_AND_KEYBOARD);
            v.setPadding(b.left, top.top, b.right, b.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    /** White status-bar icons, for screens whose top is brand blue. */
    private static void lightIcons(Activity a) {
        WindowInsetsControllerCompat c =
                WindowCompat.getInsetsController(a.getWindow(), a.getWindow().getDecorView());
        c.setAppearanceLightStatusBars(false);
    }
}
