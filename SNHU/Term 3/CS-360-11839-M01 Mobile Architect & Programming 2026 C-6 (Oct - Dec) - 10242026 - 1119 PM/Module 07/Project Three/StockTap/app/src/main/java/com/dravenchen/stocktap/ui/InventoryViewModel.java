package com.dravenchen.stocktap.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.dravenchen.stocktap.Event;
import com.dravenchen.stocktap.R;
import com.dravenchen.stocktap.StockTapApp;
import com.dravenchen.stocktap.data.InventoryRepository;
import com.dravenchen.stocktap.data.Item;

import java.util.List;

/** Holds the grid's search and sort through rotations and passes changes to the database. */
public class InventoryViewModel extends AndroidViewModel {

    private final StockTapApp app;
    private final InventoryRepository inventory;
    private final long userId;

    private final LiveData<List<Item>> items;
    private final MediatorLiveData<GridContent> content = new MediatorLiveData<>();
    private final MutableLiveData<Event<Item>> deleted = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> messages = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> firstLogin = new MutableLiveData<>();

    private String query = "";
    private SortMode sortMode = SortMode.ORDER_ADDED;

    public InventoryViewModel(@NonNull Application application) {
        super(application);
        app = (StockTapApp) application;
        inventory = app.inventory();
        userId = app.session().userId();

        // Room emits a new list after every change, so the grid never needs a manual refresh.
        items = inventory.observeItems();
        content.addSource(items, list -> rebuildContent());

        app.background().execute(() -> {
            // No saved alert settings means this user has not been shown that screen yet.
            if (app.database().alertSettings().findByUser(userId) == null) {
                firstLogin.postValue(new Event<>(true));
            }
        });
    }

    LiveData<GridContent> content() {
        return content;
    }

    /** Emits an item that was just deleted, so the screen can offer Undo. */
    LiveData<Event<Item>> deleted() {
        return deleted;
    }

    LiveData<Event<String>> messages() {
        return messages;
    }

    LiveData<Event<String>> alertNotices() {
        return app.alertNotifier().notices();
    }

    LiveData<Event<Boolean>> firstLogin() {
        return firstLogin;
    }

    String query() {
        return query;
    }

    SortMode sortMode() {
        return sortMode;
    }

    void search(String newQuery) {
        query = newQuery;
        rebuildContent();
    }

    void sortBy(SortMode newSortMode) {
        sortMode = newSortMode;
        rebuildContent();
    }

    void adjustQuantity(Item item, int delta) {
        app.background().execute(() -> inventory.adjustQuantity(item.id, delta, userId));
    }

    void delete(long itemId) {
        app.background().execute(() -> {
            // Read the row again first, so Undo restores its latest count.
            Item item = inventory.findItem(itemId);
            if (item != null) {
                inventory.delete(item);
                deleted.postValue(new Event<>(item));
            }
        });
    }

    void undoDelete(Item item) {
        app.background().execute(() -> {
            if (!inventory.restore(item)) {
                messages.postValue(new Event<>(app.getString(R.string.undo_failed, item.name)));
            }
        });
    }

    void logOut() {
        app.session().end();
    }

    private void rebuildContent() {
        List<Item> current = items.getValue();
        if (current != null) { // null until the first read of the database finishes
            content.setValue(new GridContent(current, query, sortMode));
        }
    }
}
