package com.dravenchen.stocktap.ui;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.annotation.StringRes;

import com.google.android.material.textfield.TextInputLayout;

/** Small helpers shared by the screens that have text fields. */
final class TextFields {

    private TextFields() {}

    static String textOf(EditText input) {
        return input.getText().toString();
    }

    static void onChange(EditText input, Runnable action) {
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { action.run(); }
        });
    }

    /** Clears a field's inline error as soon as the user edits the field. */
    static void clearErrorOnEdit(EditText input, TextInputLayout layout) {
        onChange(input, () -> layout.setError(null));
    }

    /** Shows {@code error} under the field if the check failed, and passes the result back. */
    static boolean check(boolean passed, TextInputLayout layout, @StringRes int error) {
        layout.setError(passed ? null : layout.getContext().getString(error));
        return passed;
    }
}
