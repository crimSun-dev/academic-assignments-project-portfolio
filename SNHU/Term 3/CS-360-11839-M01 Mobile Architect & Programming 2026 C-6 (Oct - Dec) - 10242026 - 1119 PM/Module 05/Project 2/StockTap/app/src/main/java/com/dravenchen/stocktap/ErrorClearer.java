package com.dravenchen.stocktap;

import android.text.Editable;
import android.text.TextWatcher;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Clears a text field's inline error as soon as the user edits the field. */
final class ErrorClearer {
    private ErrorClearer() {}

    static void attach(TextInputEditText input, TextInputLayout layout) {
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { layout.setError(null); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }
}
