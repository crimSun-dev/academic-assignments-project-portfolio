package com.dravenchen.stocktap;

import android.Manifest;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Asks for SEND_SMS only when the user turns alerts on, explains the result on screen,
 * and keeps the rest of the app working if the user says no.
 * The switches and phone number are saved so the grid can send the out-of-stock and low-stock texts.
 */
public class AlertSettingsActivity extends AppCompatActivity {

    private MaterialSwitch smsSwitch, lowSwitch;
    private TextView permStatus;
    private TextInputLayout phoneLayout;
    private TextInputEditText phoneInput;
    private boolean sendTestAfterGrant = false;

    private final CompoundButton.OnCheckedChangeListener switchListener = (button, checked) -> {
        if (checked && !SmsAlerts.hasPermission(this)) {
            this.smsPermission.launch(Manifest.permission.SEND_SMS);
        }
        persist();
    };

    private final ActivityResultLauncher<String> smsPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                showPermissionState(granted);
                if (granted && sendTestAfterGrant) {
                    sendTest();
                }
                sendTestAfterGrant = false;
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alert_settings);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        EdgeInsets.apply(this, findViewById(android.R.id.content), toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        smsSwitch = findViewById(R.id.smsSwitch);
        lowSwitch = findViewById(R.id.lowSwitch);
        permStatus = findViewById(R.id.permStatus);
        phoneLayout = findViewById(R.id.phoneLayout);
        phoneInput = findViewById(R.id.phoneInput);

        // Restore saved settings before attaching listeners so nothing re-triggers.
        phoneInput.setText(SmsAlerts.phone(this));
        boolean granted = SmsAlerts.hasPermission(this);
        smsSwitch.setChecked(granted && SmsAlerts.isOn(this));
        lowSwitch.setChecked(granted && SmsAlerts.isLowOn(this));
        if (granted) {
            showPermissionState(true);
        }

        smsSwitch.setOnCheckedChangeListener(switchListener);
        lowSwitch.setOnCheckedChangeListener(switchListener);
        phoneInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                phoneLayout.setError(null);
            }
            @Override public void afterTextChanged(Editable s) { persist(); }
        });

        findViewById(R.id.testButton).setOnClickListener(v -> {
            if (!validPhone()) return;
            if (SmsAlerts.hasPermission(this)) {
                sendTest();
            } else {
                Toast.makeText(this, R.string.test_blocked, Toast.LENGTH_SHORT).show();
                sendTestAfterGrant = true;
                smsPermission.launch(Manifest.permission.SEND_SMS);
            }
        });
    }

    private void persist() {
        String phone = phoneInput.getText() == null ? "" : phoneInput.getText().toString();
        SmsAlerts.save(this, smsSwitch.isChecked(), lowSwitch.isChecked(), phone);
    }

    private void showPermissionState(boolean granted) {
        permStatus.setText(granted ? R.string.perm_granted : R.string.perm_denied);
        permStatus.setTextColor(ContextCompat.getColor(this, granted ? R.color.ok : R.color.out));
        if (!granted) {
            // Denied: both alerts switch off and nothing is ever sent.
            for (MaterialSwitch s : new MaterialSwitch[] {smsSwitch, lowSwitch}) {
                s.setOnCheckedChangeListener(null);
                s.setChecked(false);
                s.setOnCheckedChangeListener(switchListener);
            }
        }
        persist();
    }

    private boolean validPhone() {
        String p = phoneInput.getText() == null ? "" : phoneInput.getText().toString().trim();
        phoneLayout.setError(p.isEmpty() ? getString(R.string.err_phone) : null);
        return !p.isEmpty();
    }

    private void sendTest() {
        String number = phoneInput.getText() == null ? "" : phoneInput.getText().toString().trim();
        boolean sent = SmsAlerts.send(this, number, getString(R.string.test_message));
        Toast.makeText(this, sent ? R.string.test_sent : R.string.test_failed, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void finish() {
        Transitions.closing(this);
        super.finish();
    }
}
