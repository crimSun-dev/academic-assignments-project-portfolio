package com.dravenchen.stocktap;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Locale;

/**
 * One form for adding a new item and editing an existing one (proposal, section 3.3).
 * Project Two keeps data in memory, so the result goes back to the grid as Intent extras;
 * Project Three will save through a ViewModel and Room instead.
 */
public class ItemEditActivity extends AppCompatActivity {

    static final String EXTRA_INDEX = "index";
    static final String EXTRA_NAME = "name";
    static final String EXTRA_SKU = "sku";
    static final String EXTRA_QTY = "qty";
    static final String EXTRA_LOW = "low";
    static final String EXTRA_LOCATION = "location";
    static final String EXTRA_OTHER_SKUS = "other_skus";
    static final String EXTRA_DELETE = "delete";
    private static final String KEY_START_STATE = "start_state";

    private TextInputLayout skuLayout;
    private TextInputEditText name, sku, qty, low, location;
    private MaterialButton saveButton;
    private int index = -1;
    private ArrayList<String> otherSkus = new ArrayList<>();
    private String startState = "";

    /** Intent for adding a new item. */
    static Intent forAdd(Context c, ArrayList<String> skus) {
        return new Intent(c, ItemEditActivity.class).putStringArrayListExtra(EXTRA_OTHER_SKUS, skus);
    }

    /** Intent for editing the item at {@code index} in the inventory. */
    static Intent forEdit(Context c, int index, Item item, ArrayList<String> otherSkus) {
        return forAdd(c, otherSkus)
                .putExtra(EXTRA_INDEX, index)
                .putExtra(EXTRA_NAME, item.name)
                .putExtra(EXTRA_SKU, item.sku)
                .putExtra(EXTRA_QTY, item.quantity)
                .putExtra(EXTRA_LOW, item.lowLevel)
                .putExtra(EXTRA_LOCATION, item.location);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_edit);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        EdgeInsets.apply(this, findViewById(android.R.id.content), toolbar);
        TextInputLayout nameLayout = findViewById(R.id.nameLayout);
        skuLayout = findViewById(R.id.skuLayout);
        TextInputLayout qtyLayout = findViewById(R.id.qtyLayout);
        name = findViewById(R.id.nameInput);
        sku = findViewById(R.id.skuInput);
        qty = findViewById(R.id.qtyInput);
        low = findViewById(R.id.lowInput);
        location = findViewById(R.id.locationInput);
        saveButton = findViewById(R.id.saveButton);
        MaterialButton deleteButton = findViewById(R.id.deleteButton);

        Intent in = getIntent();
        ArrayList<String> skus = in.getStringArrayListExtra(EXTRA_OTHER_SKUS);
        if (skus != null) otherSkus = skus;
        index = in.getIntExtra(EXTRA_INDEX, -1);
        boolean editing = index >= 0;

        toolbar.setTitle(editing ? R.string.edit_title_edit : R.string.edit_title_add);
        if (editing && savedInstanceState == null) {
            name.setText(in.getStringExtra(EXTRA_NAME));
            sku.setText(in.getStringExtra(EXTRA_SKU));
            qty.setText(String.valueOf(in.getIntExtra(EXTRA_QTY, 0)));
            int lowLevel = in.getIntExtra(EXTRA_LOW, 0);
            low.setText(lowLevel > 0 ? String.valueOf(lowLevel) : "");
            location.setText(in.getStringExtra(EXTRA_LOCATION));
        }
        deleteButton.setVisibility(editing ? View.VISIBLE : View.GONE);
        // After a rotation the fields are restored later, so keep the original snapshot instead.
        startState = savedInstanceState != null
                ? savedInstanceState.getString(KEY_START_STATE, "")
                : currentState();

        // Save stays disabled until the required fields have something in them.
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { updateSaveEnabled(); }
        };
        name.addTextChangedListener(watcher);
        qty.addTextChangedListener(watcher);
        ErrorClearer.attach(name, nameLayout);
        ErrorClearer.attach(sku, skuLayout);
        ErrorClearer.attach(qty, qtyLayout);
        updateSaveEnabled();

        saveButton.setOnClickListener(v -> save());
        deleteButton.setOnClickListener(v -> confirmDelete());
        toolbar.setNavigationOnClickListener(v -> leave());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                leave();
            }
        });
    }

    private static String text(TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    private String currentState() {
        return text(name) + "\n" + text(sku) + "\n" + text(qty) + "\n" + text(low) + "\n" + text(location);
    }

    private void updateSaveEnabled() {
        saveButton.setEnabled(!text(name).isEmpty() && !text(qty).isEmpty());
    }

    private void save() {
        String skuText = text(sku);
        if (!skuText.isEmpty()) {
            for (String other : otherSkus) {
                if (other.equalsIgnoreCase(skuText)) {
                    skuLayout.setError(getString(R.string.err_sku_taken));
                    sku.requestFocus();
                    return;
                }
            }
        }
        String lowText = text(low);
        Intent result = new Intent()
                .putExtra(EXTRA_INDEX, index)
                .putExtra(EXTRA_NAME, text(name))
                .putExtra(EXTRA_SKU, skuText.toUpperCase(Locale.US))
                .putExtra(EXTRA_QTY, Integer.parseInt(text(qty)))
                .putExtra(EXTRA_LOW, lowText.isEmpty() ? 0 : Integer.parseInt(lowText))
                .putExtra(EXTRA_LOCATION, text(location));
        setResult(RESULT_OK, result);
        finish();
    }

    private void confirmDelete() {
        String itemName = getIntent().getStringExtra(EXTRA_NAME);
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.delete_confirm_title, itemName))
                .setMessage(R.string.delete_confirm_body)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    setResult(RESULT_OK, new Intent()
                            .putExtra(EXTRA_INDEX, index)
                            .putExtra(EXTRA_DELETE, true));
                    finish();
                })
                .show();
    }

    /** Back or Up: ask before throwing away unsaved changes. */
    private void leave() {
        if (currentState().equals(startState)) {
            finish();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.discard_title)
                .setMessage(R.string.discard_body)
                .setNegativeButton(R.string.keep_editing, null)
                .setPositiveButton(R.string.discard, (d, w) -> finish())
                .show();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_START_STATE, startState);
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        updateSaveEnabled(); // fields may have been restored after onCreate
    }

    @Override
    public void finish() {
        Transitions.closing(this);
        super.finish();
    }
}
