package com.dravenchen.stocktap;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.app.ActivityOptionsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Inventory grid screen (proposal, section 3.2): the hub every other screen is one step from. */
public class InventoryActivity extends AppCompatActivity implements InventoryAdapter.Listener {

    private InventoryViewModel vm;
    private final List<Item> shown = new ArrayList<>();
    private InventoryAdapter adapter;
    private View emptyState;
    private TextView emptyTitle, emptyBody, summary;
    private RecyclerView grid;

    private final ActivityResultLauncher<Intent> editLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this::onEditResult);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);
        vm = new ViewModelProvider(this).get(InventoryViewModel.class);

        grid = findViewById(R.id.grid);
        emptyState = findViewById(R.id.emptyState);
        emptyTitle = findViewById(R.id.emptyTitle);
        emptyBody = findViewById(R.id.emptyBody);
        summary = findViewById(R.id.summaryText);

        // 2 columns on a phone, 3 on a medium window or landscape phone, 4 on a tablet.
        int widthDp = getResources().getConfiguration().screenWidthDp;
        int spans = widthDp >= 840 ? 4 : widthDp >= 480 ? 3 : 2;
        grid.setLayoutManager(new GridLayoutManager(this, spans));
        adapter = new InventoryAdapter(shown, this);
        grid.setAdapter(adapter);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        EdgeInsets.apply(this, findViewById(android.R.id.content), toolbar);
        setUpMenu(toolbar.getMenu());
        toolbar.setOnMenuItemClickListener(this::onMenuItem);

        ExtendedFloatingActionButton fab = findViewById(R.id.addFab);
        fab.setOnClickListener(v -> openEditor(ItemEditActivity.forAdd(this, skusExcept(null))));
        refresh();

        // Alert Settings opens once, automatically, after the first login on this device.
        if (savedInstanceState == null && SmsAlerts.firstLogin(this)) {
            grid.post(() -> Transitions.forward(this, new Intent(this, AlertSettingsActivity.class)));
        }
    }

    // ---------------------------------------------------------------- toolbar: search and sort

    private void setUpMenu(Menu menu) {
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView search = (SearchView) searchItem.getActionView();
        if (search != null) {
            search.setQueryHint(getString(R.string.search_hint));
            if (!vm.query.isEmpty()) {
                searchItem.expandActionView();
                search.setQuery(vm.query, false);
            }
            search.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String q) {
                    search.clearFocus();
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String q) {
                    vm.query = q;
                    refresh();
                    return true;
                }
            });
        }
        int checked = vm.sortMode == InventoryViewModel.SORT_EMPTY_FIRST ? R.id.sort_empty_first
                : vm.sortMode == InventoryViewModel.SORT_NAME ? R.id.sort_name : R.id.sort_default;
        menu.findItem(checked).setChecked(true);
    }

    private boolean onMenuItem(MenuItem mi) {
        int id = mi.getItemId();
        if (id == R.id.sort_default || id == R.id.sort_empty_first || id == R.id.sort_name) {
            mi.setChecked(true);
            vm.sortMode = id == R.id.sort_empty_first ? InventoryViewModel.SORT_EMPTY_FIRST
                    : id == R.id.sort_name ? InventoryViewModel.SORT_NAME : InventoryViewModel.SORT_DEFAULT;
            refresh();
            return true;
        } else if (id == R.id.action_alerts) {
            Transitions.forward(this, new Intent(this, AlertSettingsActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            Transitions.backward(this, new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return false;
    }

    // ---------------------------------------------------------------- list

    private static int stockRank(Item i) {
        return i.isOut() ? 0 : i.isLow() ? 1 : 2;
    }

    /** Applies the search text and sort order, then updates only the cards that moved. */
    private void refresh() {
        List<Item> next = new ArrayList<>();
        String q = vm.query.trim().toLowerCase(Locale.getDefault());
        for (Item i : vm.items) {
            if (q.isEmpty()
                    || i.name.toLowerCase(Locale.getDefault()).contains(q)
                    || i.sku.toLowerCase(Locale.getDefault()).contains(q)) {
                next.add(i);
            }
        }
        if (vm.sortMode == InventoryViewModel.SORT_EMPTY_FIRST) {
            next.sort(Comparator.comparingInt(InventoryActivity::stockRank));
        } else if (vm.sortMode == InventoryViewModel.SORT_NAME) {
            next.sort((a, b) -> a.name.compareToIgnoreCase(b.name));
        }

        List<Item> old = new ArrayList<>(shown);
        DiffUtil.DiffResult diff = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override public int getOldListSize() { return old.size(); }
            @Override public int getNewListSize() { return next.size(); }
            @Override public boolean areItemsTheSame(int o, int n) { return old.get(o) == next.get(n); }
            @Override public boolean areContentsTheSame(int o, int n) { return true; }
        });
        shown.clear();
        shown.addAll(next);
        diff.dispatchUpdatesTo(adapter);
        refreshChrome();
    }

    private void refreshChrome() {
        int low = 0, out = 0;
        for (Item i : vm.items) {
            if (i.isOut()) out++;
            else if (i.isLow()) low++;
        }
        String count = getResources().getQuantityString(R.plurals.summary_items, vm.items.size(), vm.items.size());
        summary.setText(getString(R.string.summary_fmt, count, low, out));

        boolean empty = shown.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        grid.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (empty) {
            boolean searching = !vm.items.isEmpty();
            emptyTitle.setText(searching ? R.string.no_matches_title : R.string.empty_title);
            emptyBody.setText(searching ? R.string.no_matches_body : R.string.empty_body);
        }
    }

    // ---------------------------------------------------------------- card actions

    @Override
    public void onQuantityChanged(Item item, int before) {
        refreshChrome();
        checkAlerts(item, before);
    }

    /** One text when a count crosses into low or out, never again while it stays there. */
    private void checkAlerts(Item item, int before) {
        if (before > 0 && item.quantity == 0) {
            if (SmsAlerts.sendOutOfStock(this, item.name)) {
                Snackbar.make(grid, getString(R.string.alert_sent, item.name), Snackbar.LENGTH_SHORT).show();
            }
        } else if (before > item.lowLevel && item.quantity > 0 && item.quantity <= item.lowLevel) {
            if (SmsAlerts.sendLowStock(this, item.name, item.quantity)) {
                Snackbar.make(grid, getString(R.string.alert_low_sent, item.name), Snackbar.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onEdit(Item item) {
        openEditor(ItemEditActivity.forEdit(this, vm.items.indexOf(item), item, skusExcept(item)));
    }

    /** Deleting is permanent, so it asks first, then still offers Undo. */
    @Override
    public void onDelete(Item item) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.delete_confirm_title, item.name))
                .setMessage(R.string.delete_confirm_body)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> deleteWithUndo(item))
                .show();
    }

    private void deleteWithUndo(Item item) {
        int index = vm.items.indexOf(item);
        if (index < 0) return;
        vm.items.remove(index);
        refresh();
        Snackbar.make(grid, getString(R.string.item_deleted, item.name), Snackbar.LENGTH_LONG)
                .setAction(R.string.undo, v -> {
                    vm.items.add(Math.min(index, vm.items.size()), item);
                    refresh();
                }).show();
    }

    // ---------------------------------------------------------------- add / edit screen

    private ArrayList<String> skusExcept(Item except) {
        ArrayList<String> skus = new ArrayList<>();
        for (Item i : vm.items) {
            if (i != except && !i.sku.isEmpty()) skus.add(i.sku);
        }
        return skus;
    }

    private void openEditor(Intent intent) {
        editLauncher.launch(intent, ActivityOptionsCompat.makeCustomAnimation(
                this, R.anim.slide_in_right, R.anim.slide_out_left));
    }

    private void onEditResult(ActivityResult result) {
        Intent data = result.getData();
        if (result.getResultCode() != RESULT_OK || data == null) return;
        int index = data.getIntExtra(ItemEditActivity.EXTRA_INDEX, -1);

        if (data.getBooleanExtra(ItemEditActivity.EXTRA_DELETE, false)) {
            if (index >= 0 && index < vm.items.size()) deleteWithUndo(vm.items.get(index));
            return;
        }

        String name = data.getStringExtra(ItemEditActivity.EXTRA_NAME);
        String sku = data.getStringExtra(ItemEditActivity.EXTRA_SKU);
        int qty = data.getIntExtra(ItemEditActivity.EXTRA_QTY, 0);
        int low = data.getIntExtra(ItemEditActivity.EXTRA_LOW, 0);
        String location = data.getStringExtra(ItemEditActivity.EXTRA_LOCATION);

        if (index >= 0 && index < vm.items.size()) {
            Item item = vm.items.get(index);
            int before = item.quantity;
            item.name = name;
            item.sku = sku == null ? "" : sku;
            item.quantity = qty;
            item.lowLevel = low;
            item.location = location;
            refresh();
            int pos = shown.indexOf(item);
            if (pos >= 0) adapter.notifyItemChanged(pos);
            checkAlerts(item, before);
        } else {
            Item item = new Item(name, sku == null ? "" : sku, qty, low, location);
            vm.items.add(item);
            refresh();
            int pos = shown.indexOf(item);
            if (pos >= 0) grid.scrollToPosition(pos);
            Snackbar.make(grid, getString(R.string.item_added, name), Snackbar.LENGTH_SHORT).show();
        }
    }
}
