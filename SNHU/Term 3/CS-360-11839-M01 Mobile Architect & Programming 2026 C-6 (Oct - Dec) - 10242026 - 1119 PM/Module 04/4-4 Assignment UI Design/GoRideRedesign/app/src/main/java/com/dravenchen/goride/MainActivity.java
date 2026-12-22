package com.dravenchen.goride;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.radiobutton.MaterialRadioButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.Locale;

/**
 * GoRide booking screen, redesigned for CS 360 Module Four.
 * Every control is a real Material 3 component; the numbers in comments
 * match the callouts in Figure 1 of the paper.
 */
public class MainActivity extends AppCompatActivity {

    private static final long FARE_LOCK_MS = 5 * 60 * 1000L;

    private MaterialCardView[] rideCards;
    private MaterialRadioButton[] rideRadios;
    private final int[] rideNames = {R.string.ride_goride, R.string.ride_gocar, R.string.ride_gocar_xl};
    private final int[] rideFares = {R.string.fare_goride, R.string.fare_gocar, R.string.fare_gocar_xl};
    private int selectedRide = 0;

    private MaterialButton btnOrder;
    private TextView txtPickup, txtDest, txtFareLock;
    private CountDownTimer fareTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        // Edge-to-edge: the app bar clears the status bar, the sheet clears the gesture bar.
        View topArea = findViewById(R.id.topArea);
        View sheetView = findViewById(R.id.sheet);
        int sheetPad = sheetView.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            topArea.setPadding(bars.left, bars.top, bars.right, 0);
            sheetView.setPadding(sheetView.getPaddingLeft(), 0, sheetView.getPaddingRight(), sheetPad + bars.bottom);
            return insets;
        });

        txtPickup = findViewById(R.id.txtPickup);
        txtDest = findViewById(R.id.txtDest);
        txtFareLock = findViewById(R.id.txtFareLock);
        btnOrder = findViewById(R.id.btnOrder);

        // (1) Top app bar
        ((com.google.android.material.appbar.MaterialToolbar) findViewById(R.id.toolbar))
                .setNavigationOnClickListener(v -> toast(R.string.back_msg));
        findViewById(R.id.btnSafety).setOnClickListener(v -> toast(R.string.safety_msg));

        // (3) My-location button
        findViewById(R.id.fabLocate).setOnClickListener(v -> {
            txtPickup.setText(R.string.pickup_address);
            toast(R.string.locate_msg);
        });

        // (4) Bottom sheet starts fully open so the whole booking is visible
        BottomSheetBehavior<?> sheet = BottomSheetBehavior.from(findViewById(R.id.sheet));
        sheet.setState(BottomSheetBehavior.STATE_EXPANDED);

        // (5) Swap pickup and destination
        findViewById(R.id.btnSwap).setOnClickListener(v -> {
            CharSequence pickup = txtPickup.getText();
            txtPickup.setText(txtDest.getText());
            txtDest.setText(pickup);
        });

        // (6) Saved places fill the destination in one tap
        findViewById(R.id.chipHome).setOnClickListener(v -> txtDest.setText(R.string.place_home_addr));
        findViewById(R.id.chipCampus).setOnClickListener(v -> txtDest.setText(R.string.dest_address));
        findViewById(R.id.chipOffice).setOnClickListener(v -> txtDest.setText(R.string.place_office_addr));
        findViewById(R.id.chipAdd).setOnClickListener(v -> toast(R.string.add_place_msg));

        // (7) Ride options behave as a single-choice group
        rideCards = new MaterialCardView[]{
                findViewById(R.id.rideGoRide), findViewById(R.id.rideGoCar), findViewById(R.id.rideGoCarXl)};
        rideRadios = new MaterialRadioButton[]{
                findViewById(R.id.radioGoRide), findViewById(R.id.radioGoCar), findViewById(R.id.radioGoCarXl)};
        for (int i = 0; i < rideCards.length; i++) {
            final int index = i;
            rideCards[i].setOnClickListener(v -> selectRide(index));
        }
        selectRide(0);

        // (8) Fare lock countdown
        startFareLock();

        // (9) Payment and promo
        findViewById(R.id.cardPayment).setOnClickListener(v -> toast(R.string.pay_msg));
        findViewById(R.id.btnPromo).setOnClickListener(v -> toast(R.string.promo_msg));

        // (10) Order
        btnOrder.setOnClickListener(v -> Snackbar.make(v,
                getString(R.string.order_sent, getString(rideNames[selectedRide])),
                Snackbar.LENGTH_LONG).setAnchorView(btnOrder).show());
    }

    private void selectRide(int index) {
        selectedRide = index;
        int primary = ContextCompat.getColor(this, R.color.primary);
        int outline = ContextCompat.getColor(this, R.color.outline_variant);
        int selectedBg = ContextCompat.getColor(this, R.color.primary_container);
        int surface = ContextCompat.getColor(this, R.color.surface);
        float density = getResources().getDisplayMetrics().density;

        for (int i = 0; i < rideCards.length; i++) {
            boolean on = i == index;
            rideCards[i].setSelected(on);
            rideCards[i].setStrokeColor(on ? primary : outline);
            rideCards[i].setStrokeWidth(Math.round((on ? 2 : 1) * density));
            rideCards[i].setCardBackgroundColor(on ? selectedBg : surface);
            rideRadios[i].setChecked(on);
        }
        btnOrder.setText(getString(R.string.order_button,
                getString(rideNames[index]), getString(rideFares[index])));
    }

    private void startFareLock() {
        if (fareTimer != null) fareTimer.cancel();
        fareTimer = new CountDownTimer(FARE_LOCK_MS - 1000, 1000) {
            @Override
            public void onTick(long msLeft) {
                long s = msLeft / 1000;
                txtFareLock.setText(getString(R.string.fare_lock,
                        String.format(Locale.US, "%d:%02d", s / 60, s % 60)));
            }

            @Override
            public void onFinish() {
                txtFareLock.setText(R.string.fare_expired);
            }
        }.start();
    }

    private void toast(@StringRes int message) {
        Snackbar.make(findViewById(R.id.main), message, Snackbar.LENGTH_SHORT)
                .setAnchorView(btnOrder).show();
    }

    @Override
    protected void onDestroy() {
        if (fareTimer != null) fareTimer.cancel();
        super.onDestroy();
    }
}
