package com.dravenchen.stocktap.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.dravenchen.stocktap.Event;
import com.dravenchen.stocktap.StockTapApp;
import com.dravenchen.stocktap.data.InventoryRepository;
import com.dravenchen.stocktap.data.Item;
import com.dravenchen.stocktap.data.ItemForm;

/** Loads one item for editing and saves the form. */
public class ItemEditViewModel extends AndroidViewModel {

    /** An item together with the name of the user who last changed it. */
    static class LoadedItem {
        final Item item;
        @Nullable final String lastEditor;

        LoadedItem(Item item, @Nullable String lastEditor) {
            this.item = item;
            this.lastEditor = lastEditor;
        }
    }

    private final StockTapApp app;
    private final InventoryRepository inventory;
    private final MutableLiveData<LoadedItem> loadedItem = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> saved = new MutableLiveData<>();
    private boolean loadStarted = false;
    private volatile boolean saving = false; // written by the background thread too

    public ItemEditViewModel(@NonNull Application application) {
        super(application);
        app = (StockTapApp) application;
        inventory = app.inventory();
    }

    LiveData<LoadedItem> loadedItem() {
        return loadedItem;
    }

    /** Emits true after a save, or false if another item already uses the SKU. */
    LiveData<Event<Boolean>> saved() {
        return saved;
    }

    void load(long itemId) {
        if (loadStarted) {
            return; // already loaded before a rotation
        }
        loadStarted = true;
        app.background().execute(() -> {
            Item item = inventory.findItem(itemId);
            if (item != null) {
                loadedItem.postValue(new LoadedItem(item, inventory.findLastEditor(item)));
            }
        });
    }

    void save(long itemId, ItemForm form) {
        if (saving) {
            return; // a double tap on Save must not add the item twice
        }
        saving = true;
        long userId = app.session().userId();
        app.background().execute(() -> {
            boolean success = inventory.save(itemId, form, userId);
            saving = success; // after a failure the user can fix the SKU and try again
            saved.postValue(new Event<>(success));
        });
    }
}
