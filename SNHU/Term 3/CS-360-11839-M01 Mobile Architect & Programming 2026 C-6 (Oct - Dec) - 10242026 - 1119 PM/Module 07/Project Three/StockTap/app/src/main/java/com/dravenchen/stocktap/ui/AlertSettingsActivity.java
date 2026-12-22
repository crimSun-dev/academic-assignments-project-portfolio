package com.dravenchen.stocktap.ui;

import android.Manifest;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.dravenchen.stocktap.R;
import com.dravenchen.stocktap.alerts.SmsSender;
import com.dravenchen.stocktap.data.AlertSettings;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Lets the user choose which stock changes to be texted about. The SMS permission is requested
 * only when an alert is turned on or a test is sent. If the user says no, both alerts switch off,
 * the screen says so, and the rest of the app keeps working.
 */
public class AlertSettingsActivity extends AppCompatActivity {

    private static final String PREF_ASKED = "sms_permission_asked";
    private static final String KEY_FILLED_IN = "filled_in";

    private AlertSettingsViewModel viewModel;
    private MaterialSwitch outSwitch;
    private MaterialSwitch lowSwitch;
    private TextInputLayout phoneLayout;
    private TextInputEditText phoneInput;
    private TextView permissionStatus;
    private View phoneSettingsButton;

    /** True once the saved settings are on screen. Until then there is nothing worth saving. */
    private boolean filledIn = false;
    private boolean sendTestAfterGrant = false;

    private final ActivityResultLauncher<String> permissionRequest = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), this::onPermissionAnswer);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alert_settings);
        viewModel = new ViewModelProvider(this).get(AlertSettingsViewModel.class);
        filledIn = savedInstanceState != null && savedInstanceState.getBoolean(KEY_FILLED_IN);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        EdgeInsets.apply(this, findViewById(android.R.id.content), toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        outSwitch = findViewById(R.id.smsSwitch);
        lowSwitch = findViewById(R.id.lowSwitch);
        phoneLayout = findViewById(R.id.phoneLayout);
        phoneInput = findViewById(R.id.phoneInput);
        permissionStatus = findViewById(R.id.permStatus);
        phoneSettingsButton = findViewById(R.id.phoneSettingsButton);

        TextFields.clearErrorOnEdit(phoneInput, phoneLayout);
        phoneSettingsButton.setOnClickListener(v -> openPhoneSettings());
        findViewById(R.id.testButton).setOnClickListener(v -> onTestTapped());
    }

    /** Runs after a rotation has restored the switches, so restoring them cannot look like a tap. */
    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        outSwitch.setOnCheckedChangeListener(this::onSwitchChanged);
        lowSwitch.setOnCheckedChangeListener(this::onSwitchChanged);
        viewModel.settings().observe(this, this::fillIn);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // The user may be coming back from the phone's settings with a different answer.
        showPermissionStatus();
    }

    private void fillIn(AlertSettings settings) {
        if (filledIn) {
            return;
        }
        boolean allowed = viewModel.smsSender().hasPermission();
        phoneInput.setText(settings.phone);
        outSwitch.setChecked(allowed && settings.outOfStockOn);
        lowSwitch.setChecked(allowed && settings.lowStockOn);
        filledIn = true;
    }

    // ---------------------------------------------------------------- SMS permission

    private void onSwitchChanged(CompoundButton changedSwitch, boolean turnedOn) {
        if (!turnedOn) {
            return;
        }
        if (viewModel.smsSender().hasPermission()) {
            checkPhone();
        } else {
            permissionRequest.launch(Manifest.permission.SEND_SMS);
        }
    }

    private void onPermissionAnswer(boolean granted) {
        getPreferences(MODE_PRIVATE).edit().putBoolean(PREF_ASKED, true).apply();
        showPermissionStatus();
        if (granted && checkPhone() && sendTestAfterGrant) {
            sendTest();
        }
        sendTestAfterGrant = false;
    }

    private void showPermissionStatus() {
        if (viewModel.smsSender().hasPermission()) {
            showStatus(R.string.perm_granted, R.color.ok, false);
        } else if (getPreferences(MODE_PRIVATE).getBoolean(PREF_ASKED, false)) {
            outSwitch.setChecked(false);
            lowSwitch.setChecked(false);
            // After a second "no" Android stops showing its prompt, so offer another way back.
            showStatus(R.string.perm_denied, R.color.out, true);
        } else {
            showStatus(R.string.perm_unknown, R.color.ink, false);
        }
    }

    private void showStatus(int text, int color, boolean offerPhoneSettings) {
        permissionStatus.setText(text);
        permissionStatus.setTextColor(ContextCompat.getColor(this, color));
        phoneSettingsButton.setVisibility(offerPhoneSettings ? View.VISIBLE : View.GONE);
    }

    private void openPhoneSettings() {
        startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", getPackageName(), null)));
    }

    // ---------------------------------------------------------------- phone number and test text

    /** Shows an error under the phone number if a text could not be sent to it. */
    private boolean checkPhone() {
        boolean valid = SmsSender.isValidPhone(TextFields.textOf(phoneInput));
        phoneLayout.setError(valid ? null : getString(R.string.err_phone));
        return valid;
    }

    private void onTestTapped() {
        if (!checkPhone()) {
            return;
        }
        if (viewModel.smsSender().hasPermission()) {
            sendTest();
        } else {
            sendTestAfterGrant = true;
            permissionRequest.launch(Manifest.permission.SEND_SMS);
        }
    }

    private void sendTest() {
        boolean sent = viewModel.smsSender()
                .send(TextFields.textOf(phoneInput), getString(R.string.test_message));
        Toast.makeText(this, sent ? R.string.test_sending : R.string.test_failed,
                Toast.LENGTH_SHORT).show();
    }

    // ---------------------------------------------------------------- saving

    /** There is no Save button: leaving the screen for any reason saves the choices. */
    @Override
    protected void onPause() {
        super.onPause();
        if (filledIn) {
            viewModel.save(
                    outSwitch.isChecked(), lowSwitch.isChecked(), TextFields.textOf(phoneInput));
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_FILLED_IN, filledIn);
    }

    @Override
    public void finish() {
        Transitions.closing(this);
        super.finish();
    }
}
