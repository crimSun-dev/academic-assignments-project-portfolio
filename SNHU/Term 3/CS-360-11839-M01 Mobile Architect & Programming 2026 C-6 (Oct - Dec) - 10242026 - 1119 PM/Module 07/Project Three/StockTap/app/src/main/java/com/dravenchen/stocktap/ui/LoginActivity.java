package com.dravenchen.stocktap.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.dravenchen.stocktap.Event;
import com.dravenchen.stocktap.R;
import com.dravenchen.stocktap.auth.AuthResult;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** The first screen. Logs in a returning user, or sends a new one to {@link SignUpActivity}. */
public class LoginActivity extends AppCompatActivity {

    private AuthViewModel viewModel;
    private TextInputLayout usernameLayout;
    private TextInputLayout passwordLayout;
    private TextInputEditText usernameInput;
    private TextInputEditText passwordInput;
    private MaterialButton loginButton;
    private MaterialButton createButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        if (viewModel.isLoggedIn()) {
            // Still logged in from last time, so skip this screen.
            startActivity(new Intent(this, InventoryActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);
        EdgeInsets.applyFull(this, findViewById(android.R.id.content));
        usernameLayout = findViewById(R.id.usernameLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        usernameInput = findViewById(R.id.usernameInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);
        createButton = findViewById(R.id.createButton);

        TextFields.clearErrorOnEdit(usernameInput, usernameLayout);
        TextFields.clearErrorOnEdit(passwordInput, passwordLayout);
        loginButton.setOnClickListener(v -> logIn());
        createButton.setOnClickListener(v -> openSignUp());
        passwordInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_DONE) {
                return false;
            }
            logIn();
            return true;
        });

        viewModel.busy().observe(this, this::showBusy);
        viewModel.result().observe(this, this::showResult);
    }

    private void logIn() {
        String username = TextFields.textOf(usernameInput);
        String password = TextFields.textOf(passwordInput);
        // Only blanks are checked here. The database decides whether the login is right.
        boolean usernameOk = TextFields.check(
                !username.trim().isEmpty(), usernameLayout, R.string.err_username_required);
        boolean passwordOk = TextFields.check(
                !password.isEmpty(), passwordLayout, R.string.err_password_required);
        if (usernameOk && passwordOk) {
            viewModel.logIn(username, password);
        }
    }

    /** Opens the sign-up screen, carrying over a username the user already typed here. */
    private void openSignUp() {
        Transitions.forward(this,
                SignUpActivity.intentFor(this, TextFields.textOf(usernameInput).trim()));
    }

    private void showBusy(boolean busy) {
        loginButton.setEnabled(!busy);
        createButton.setEnabled(!busy);
        loginButton.setText(busy ? R.string.checking : R.string.log_in);
    }

    private void showResult(Event<AuthResult> event) {
        AuthResult result = event.takeOnce();
        if (result == null) {
            return;
        }
        switch (result) {
            case SUCCESS:
                Transitions.forward(this, new Intent(this, InventoryActivity.class));
                finish(); // so Back from the grid leaves the app instead of returning here
                break;
            case USER_NOT_FOUND:
                usernameLayout.setError(getString(R.string.err_user_not_found));
                break;
            case WRONG_PASSWORD:
                passwordLayout.setError(getString(R.string.err_wrong_password));
                break;
            default:
                break; // USERNAME_TAKEN can only come from the Create account screen
        }
    }
}
