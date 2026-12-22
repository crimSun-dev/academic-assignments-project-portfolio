package com.dravenchen.stocktap.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateUtils;
import android.view.View;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.dravenchen.stocktap.Event;
import com.dravenchen.stocktap.R;
import com.dravenchen.stocktap.data.InventoryRepository;
import com.dravenchen.stocktap.data.Item;
import com.dravenchen.stocktap.data.ItemForm;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** One form for adding a new item and for editing an existing one. */
public class ItemEditActivity extends AppCompatActivity {

    /** Result: the user chose to delete the item with this id. */
    static final String EXTRA_DELETE_ID = "delete_id";
    /** Result: the name of an item that was just added. */
    static final String EXTRA_ADDED_NAME = "added_name";

    private static final String EXTRA_ITEM_ID = "item_id";
    private static final String KEY_ORIGINAL_TEXT = "original_text";

    private ItemEditViewModel viewModel;
    private long itemId;
    private TextInputLayout skuLayout;
    private TextInputEditText nameInput;
    private TextInputEditText skuInput;
    private TextInputEditText quantityInput;
    private TextInputEditText lowLevelInput;
    private TextInputEditText locationInput;
    private TextView lastChanged;
    private MaterialButton saveButton;

    /** The form's text before the user touched it, or null while the item is still loading. */
    private String originalText;

    /** Opens the form for an existing item, or a blank one for {@code NEW_ITEM_ID}. */
    static Intent intentFor(Context context, long itemId) {
        return new Intent(context, ItemEditActivity.class).putExtra(EXTRA_ITEM_ID, itemId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_edit);
        viewModel = new ViewModelProvider(this).get(ItemEditViewModel.class);
        itemId = getIntent().getLongExtra(EXTRA_ITEM_ID, InventoryRepository.NEW_ITEM_ID);
        if (savedInstanceState != null) {
            originalText = savedInstanceState.getString(KEY_ORIGINAL_TEXT);
        }

        setUpToolbar();
        setUpFields();
        setUpButtons();
        viewModel.saved().observe(this, this::onSaved);
        if (isEditing()) {
            viewModel.loadedItem().observe(this, this::showItem);
            viewModel.load(itemId);
        } else if (originalText == null) {
            originalText = currentText();
        }
    }

    private boolean isEditing() {
        return itemId != InventoryRepository.NEW_ITEM_ID;
    }

    private void setUpToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        EdgeInsets.apply(this, findViewById(android.R.id.content), toolbar);
        toolbar.setTitle(isEditing() ? R.string.edit_title_edit : R.string.edit_title_add);
        toolbar.setNavigationOnClickListener(v -> leave());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                leave();
            }
        });
    }

    private void setUpFields() {
        skuLayout = findViewById(R.id.skuLayout);
        nameInput = findViewById(R.id.nameInput);
        skuInput = findViewById(R.id.skuInput);
        quantityInput = findViewById(R.id.qtyInput);
        lowLevelInput = findViewById(R.id.lowInput);
        locationInput = findViewById(R.id.locationInput);
        lastChanged = findViewById(R.id.lastChangedText);

        TextFields.clearErrorOnEdit(skuInput, skuLayout);
        // Save stays disabled until the required fields are usable.
        TextFields.onChange(nameInput, this::updateSaveButton);
        TextFields.onChange(quantityInput, this::updateSaveButton);
        TextFields.onChange(lowLevelInput, this::updateSaveButton);
    }

    private void setUpButtons() {
        saveButton = findViewById(R.id.saveButton);
        saveButton.setOnClickListener(v -> viewModel.save(itemId, readForm()));
        View deleteButton = findViewById(R.id.deleteButton);
        deleteButton.setVisibility(isEditing() ? View.VISIBLE : View.GONE);
        deleteButton.setOnClickListener(v -> confirmDelete());
    }

    private void updateSaveButton() {
        saveButton.setEnabled(readForm().isValid());
    }

    private void showItem(ItemEditViewModel.LoadedItem loaded) {
        Item item = loaded.item;
        if (loaded.lastEditor != null) {
            String when = DateUtils.formatDateTime(this, item.updatedAt,
                    DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_TIME);
            lastChanged.setText(getString(R.string.last_changed, loaded.lastEditor, when));
            lastChanged.setVisibility(View.VISIBLE);
        }
        if (originalText != null) {
            return; // after a rotation, keep what the user has typed
        }
        nameInput.setText(item.name);
        skuInput.setText(item.sku);
        quantityInput.setText(String.valueOf(item.quantity));
        lowLevelInput.setText(item.lowStockLevel == 0 ? "" : String.valueOf(item.lowStockLevel));
        locationInput.setText(item.location);
        originalText = currentText();
    }

    private ItemForm readForm() {
        return new ItemForm(
                TextFields.textOf(nameInput),
                TextFields.textOf(skuInput),
                TextFields.textOf(quantityInput),
                TextFields.textOf(lowLevelInput),
                TextFields.textOf(locationInput));
    }

    /** All five fields as one string, used to tell whether anything was edited. */
    private String currentText() {
        return String.join("\n",
                TextFields.textOf(nameInput),
                TextFields.textOf(skuInput),
                TextFields.textOf(quantityInput),
                TextFields.textOf(lowLevelInput),
                TextFields.textOf(locationInput));
    }

    private void onSaved(Event<Boolean> event) {
        Boolean success = event.takeOnce();
        if (success == null) {
            return;
        }
        if (!success) {
            skuLayout.setError(getString(R.string.err_sku_taken));
            skuInput.requestFocus();
            return;
        }
        Intent result = new Intent();
        if (!isEditing()) {
            result.putExtra(EXTRA_ADDED_NAME, TextFields.textOf(nameInput).trim());
        }
        setResult(RESULT_OK, result);
        finish();
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.delete_confirm_title, TextFields.textOf(nameInput)))
                .setMessage(R.string.delete_confirm_body)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    setResult(RESULT_OK, new Intent().putExtra(EXTRA_DELETE_ID, itemId));
                    finish();
                })
                .show();
    }

    /** Back or Up: ask before throwing away unsaved changes. */
    private void leave() {
        if (originalText == null || originalText.equals(currentText())) {
            finish();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.discard_title)
                .setMessage(R.string.discard_body)
                .setNegativeButton(R.string.keep_editing, null)
                .setPositiveButton(R.string.discard, (dialog, which) -> finish())
                .show();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_ORIGINAL_TEXT, originalText);
    }

    @Override
    public void finish() {
        Transitions.closing(this);
        super.finish();
    }
}
