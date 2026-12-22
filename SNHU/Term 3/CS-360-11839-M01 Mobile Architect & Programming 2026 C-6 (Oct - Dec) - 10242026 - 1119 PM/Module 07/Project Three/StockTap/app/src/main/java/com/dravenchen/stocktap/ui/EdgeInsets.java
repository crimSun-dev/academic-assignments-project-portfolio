package com.dravenchen.stocktap.ui;

import android.app.Activity;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dravenchen.stocktap.R;

/**
 * Keeps content clear of the status bar, navigation bar and on-screen keyboard
 * when the window draws edge to edge (the default on Android 15 and newer).
 */
final class EdgeInsets {

    private static final int TOOLBAR_HEIGHT_DP = 56;
    private static final int BARS = WindowInsetsCompat.Type.systemBars();
    private static final int BARS_AND_KEYBOARD = BARS | WindowInsetsCompat.Type.ime();

    private EdgeInsets() {}

    /** Extends the toolbar up behind the status bar and pads the other three sides of the screen. */
    static void apply(Activity activity, View root, View toolbar) {
        useWhiteStatusBarIcons(activity);
        int toolbarHeight = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP,
                TOOLBAR_HEIGHT_DP, root.getResources().getDisplayMetrics());
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            int statusBarHeight = windowInsets.getInsets(BARS).top;
            toolbar.setPadding(
                    toolbar.getPaddingLeft(), statusBarHeight, toolbar.getPaddingRight(), 0);
            ViewGroup.LayoutParams params = toolbar.getLayoutParams();
            params.height = toolbarHeight + statusBarHeight;
            toolbar.setLayoutParams(params);

            Insets edges = windowInsets.getInsets(BARS_AND_KEYBOARD);
            view.setPadding(edges.left, 0, edges.right, edges.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    /** For the Login screen, which has no toolbar: pads all four sides. */
    static void applyFull(Activity activity, View root) {
        useWhiteStatusBarIcons(activity);
        activity.getWindow().getDecorView()
                .setBackgroundColor(ContextCompat.getColor(activity, R.color.brand));
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            int statusBarHeight = windowInsets.getInsets(BARS).top;
            Insets edges = windowInsets.getInsets(BARS_AND_KEYBOARD);
            view.setPadding(edges.left, statusBarHeight, edges.right, edges.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    /** Every screen has brand blue at the top, so dark icons would be hard to see. */
    private static void useWhiteStatusBarIcons(Activity activity) {
        WindowCompat.getInsetsController(activity.getWindow(), activity.getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);
    }
}
