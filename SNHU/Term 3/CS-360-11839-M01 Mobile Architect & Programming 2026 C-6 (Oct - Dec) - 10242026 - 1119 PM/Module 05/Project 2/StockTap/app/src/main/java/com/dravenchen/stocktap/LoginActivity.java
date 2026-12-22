package com.dravenchen.stocktap;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Project Two: UI only. Both buttons validate the fields and move on to the grid.
 * Project Three connects them to the users table.
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout usernameLayout, passwordLayout;
    private TextInputEditText usernameInput, passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        usernameLayout = findViewById(R.id.usernameLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        usernameInput = findViewById(R.id.usernameInput);
        passwordInput = findViewById(R.id.passwordInput);
        EdgeInsets.applyFull(this, findViewById(android.R.id.content));
        usernameInput.addTextChangedListener(new SimpleWatcher(() -> usernameLayout.setError(null)));
        passwordInput.addTextChangedListener(new SimpleWatcher(() -> passwordLayout.setError(null)));
        MaterialButton login = findViewById(R.id.loginButton);
        MaterialButton create = findViewById(R.id.createButton);

        login.setOnClickListener(v -> submit(false));
        create.setOnClickListener(v -> submit(true));
        passwordInput.setOnEditorActionListener((tv, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit(false);
                return true;
            }
            return false;
        });
    }

    private void submit(boolean creating) {
        usernameLayout.setError(null);
        passwordLayout.setError(null);

        String user = text(usernameInput).trim();
        String pass = text(passwordInput);
        boolean ok = true;
        if (user.isEmpty()) {
            usernameLayout.setError(getString(R.string.err_username_required));
            ok = false;
        }
        if (pass.isEmpty()) {
            passwordLayout.setError(getString(R.string.err_password_required));
            ok = false;
        } else if (creating && pass.length() < 6) {
            passwordLayout.setError(getString(R.string.err_password_short));
            ok = false;
        }
        if (!ok) {
            return;
        }
        if (creating) {
            Toast.makeText(this, R.string.account_created, Toast.LENGTH_SHORT).show();
        }
        Transitions.forward(this, new Intent(this, InventoryActivity.class));
        finish();
    }

    /** Clears a field's error as soon as the user edits it. */
    private static class SimpleWatcher implements android.text.TextWatcher {
        private final Runnable onChange;

        SimpleWatcher(Runnable onChange) {
            this.onChange = onChange;
        }

        @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
        @Override public void onTextChanged(CharSequence s, int a, int b, int c) { onChange.run(); }
        @Override public void afterTextChanged(android.text.Editable s) {}
    }

    private static String text(TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString();
    }
}
