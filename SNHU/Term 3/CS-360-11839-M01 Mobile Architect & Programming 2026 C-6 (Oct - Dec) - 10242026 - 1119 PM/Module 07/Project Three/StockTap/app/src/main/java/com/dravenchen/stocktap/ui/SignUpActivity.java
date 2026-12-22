package com.dravenchen.stocktap.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.autofill.AutofillManager;
import android.view.inputmethod.EditorInfo;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.dravenchen.stocktap.Event;
import com.dravenchen.stocktap.R;
import com.dravenchen.stocktap.auth.AuthResult;
import com.dravenchen.stocktap.auth.CredentialRules;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Creates a new account. The rules are shown under each field before the user types, and a
 * username that is already in the database is refused.
 */
public class SignUpActivity extends AppCompatActivity {

    private static final String EXTRA_USERNAME = "username";

    private AuthViewModel viewModel;
    private TextInputLayout usernameLayout;
    private TextInputLayout passwordLayout;
    private TextInputLayout confirmLayout;
    private TextInputEditText usernameInput;
    private TextInputEditText passwordInput;
    private TextInputEditText confirmInput;
    private MaterialButton createButton;

    /** Opens the form with {@code username} already filled in. It may be empty. */
    static Intent intentFor(Context context, String username) {
        return new Intent(context, SignUpActivity.class).putExtra(EXTRA_USERNAME, username);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        EdgeInsets.apply(this, findViewById(android.R.id.content), toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        setUpFields();
        if (savedInstanceState == null) { // after a rotation Android restores the text itself
            usernameInput.setText(getIntent().getStringExtra(EXTRA_USERNAME));
        }

        viewModel.busy().observe(this, this::showBusy);
        viewModel.result().observe(this, this::showResult);
    }

    private void setUpFields() {
        usernameLayout = findViewById(R.id.usernameLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        confirmLayout = findViewById(R.id.confirmLayout);
        usernameInput = findViewById(R.id.usernameInput);
        passwordInput = findViewById(R.id.passwordInput);
        confirmInput = findViewById(R.id.confirmInput);
        createButton = findViewById(R.id.createButton);

        TextFields.clearErrorOnEdit(usernameInput, usernameLayout);
        TextFields.clearErrorOnEdit(passwordInput, passwordLayout);
        // Editing either password can fix a mismatch, so both clear that error.
        TextFields.clearErrorOnEdit(passwordInput, confirmLayout);
        TextFields.clearErrorOnEdit(confirmInput, confirmLayout);

        createButton.setOnClickListener(v -> createAccount());
        confirmInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_DONE) {
                return false;
            }
            createAccount();
            return true;
        });
    }

    /** Checks all three fields first, so every problem shows at once. */
    private void createAccount() {
        String username = TextFields.textOf(usernameInput);
        String password = TextFields.textOf(passwordInput);
        boolean usernameOk = TextFields.check(CredentialRules.isUsernameAllowed(username),
                usernameLayout, R.string.err_username_length);
        boolean passwordOk = TextFields.check(CredentialRules.isPasswordAllowed(password),
                passwordLayout, R.string.err_password_short);
        boolean confirmOk = TextFields.check(password.equals(TextFields.textOf(confirmInput)),
                confirmLayout, R.string.err_password_mismatch);
        if (usernameOk && passwordOk && confirmOk) {
            viewModel.createAccount(username, password);
        }
    }

    private void showBusy(boolean busy) {
        createButton.setEnabled(!busy);
        createButton.setText(busy ? R.string.creating_account : R.string.create_account);
    }

    private void showResult(Event<AuthResult> event) {
        AuthResult result = event.takeOnce();
        if (result == AuthResult.SUCCESS) {
            Transitions.forward(this, new Intent(this, InventoryActivity.class));
            finishAffinity(); // also closes Login, so Back from the grid leaves the app
        } else if (result == AuthResult.USERNAME_TAKEN) {
            usernameLayout.setError(getString(R.string.err_username_taken));
            usernameInput.requestFocus();
        }
    }

    /** Leaving without an account. A successful sign-up closes through finishAffinity instead. */
    @Override
    public void finish() {
        // Otherwise Android offers to save a password for an account that was never created.
        getSystemService(AutofillManager.class).cancel();
        Transitions.closing(this);
        super.finish();
    }
}
