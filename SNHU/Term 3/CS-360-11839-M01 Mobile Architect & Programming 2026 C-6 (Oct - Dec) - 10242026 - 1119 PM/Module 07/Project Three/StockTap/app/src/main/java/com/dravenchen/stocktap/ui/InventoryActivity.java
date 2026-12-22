package com.dravenchen.stocktap.ui;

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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.dravenchen.stocktap.Event;
import com.dravenchen.stocktap.R;
import com.dravenchen.stocktap.data.InventoryRepository;
import com.dravenchen.stocktap.data.Item;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/** The home screen: a grid with one card for every item in the database. */
public class InventoryActivity extends AppCompatActivity implements InventoryAdapter.Listener {

    /** Window widths, in dp, at which the grid gains a column. */
    private static final int MEDIUM_WIDTH = 480;
    private static final int TABLET_WIDTH = 840;
    private static final long NOTHING_SHOWN_YET = -1;
    /** Longer than a normal message, so there is time to notice a mistake and reach Undo. */
    private static final int UNDO_MILLIS = 8_000;

    private InventoryViewModel viewModel;
    private InventoryAdapter adapter;
    private RecyclerView grid;
    private View addButton;
    private View emptyState;
    private TextView emptyTitle;
    private TextView emptyBody;
    private TextView summary;
    private long newestIdShown = NOTHING_SHOWN_YET;

    private final ActivityResultLauncher<Intent> editor = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), this::onEditorClosed);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);
        viewModel = new ViewModelProvider(this).get(InventoryViewModel.class);

        emptyState = findViewById(R.id.emptyState);
        emptyTitle = findViewById(R.id.emptyTitle);
        emptyBody = findViewById(R.id.emptyBody);
        summary = findViewById(R.id.summaryText);
        addButton = findViewById(R.id.addFab);
        addButton.setOnClickListener(v -> openEditor(InventoryRepository.NEW_ITEM_ID));

        setUpGrid();
        setUpToolbar();
        observeViewModel();
    }

    private void setUpGrid() {
        int widthDp = getResources().getConfiguration().screenWidthDp;
        int columns = widthDp >= TABLET_WIDTH ? 4 : widthDp >= MEDIUM_WIDTH ? 3 : 2;
        adapter = new InventoryAdapter(this);
        grid = findViewById(R.id.grid);
        grid.setLayoutManager(new GridLayoutManager(this, columns));
        grid.setAdapter(adapter);
        // Without this, a card fades out and back in on every plus or minus tap.
        SimpleItemAnimator animator = (SimpleItemAnimator) grid.getItemAnimator();
        if (animator != null) {
            animator.setSupportsChangeAnimations(false);
        }
    }

    private void observeViewModel() {
        viewModel.content().observe(this, this::showContent);
        viewModel.deleted().observe(this, this::offerUndo);
        viewModel.messages().observe(this, this::showMessage);
        viewModel.alertNotices().observe(this, this::showMessage);
        viewModel.firstLogin().observe(this, event -> {
            if (event.takeOnce() != null) {
                openAlertSettings();
            }
        });
    }

    // ---------------------------------------------------------------- toolbar: search, sort, menu

    private void setUpToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        EdgeInsets.apply(this, findViewById(android.R.id.content), toolbar);
        Menu menu = toolbar.getMenu();
        setUpSearch(menu.findItem(R.id.action_search));
        menu.findItem(menuIdFor(viewModel.sortMode())).setChecked(true);
        toolbar.setOnMenuItemClickListener(this::onMenuItem);
    }

    private void setUpSearch(MenuItem searchItem) {
        SearchView searchView = (SearchView) searchItem.getActionView();
        if (searchView == null) {
            return;
        }
        searchView.setQueryHint(getString(R.string.search_hint));
        // Put the search text back after a rotation, before listening for changes to it.
        String query = viewModel.query();
        if (!query.isEmpty()) {
            searchItem.expandActionView();
            searchView.setQuery(query, false);
            // Android gives the search box focus again later, and the keyboard would then cover the
            // results. Posting this runs it after that.
            searchView.post(searchView::clearFocus);
        }
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String text) {
                searchView.clearFocus(); // the results already show; this just hides the keyboard
                return true;
            }

            @Override
            public boolean onQueryTextChange(String text) {
                viewModel.search(text);
                return true;
            }
        });
    }

    private static int menuIdFor(SortMode sortMode) {
        switch (sortMode) {
            case EMPTY_FIRST:
                return R.id.sort_empty_first;
            case NAME:
                return R.id.sort_name;
            default:
                return R.id.sort_default;
        }
    }

    private boolean onMenuItem(MenuItem menuItem) {
        int id = menuItem.getItemId();
        if (id == R.id.action_alerts) {
            openAlertSettings();
            return true;
        }
        if (id == R.id.action_logout) {
            logOut();
            return true;
        }
        for (SortMode sortMode : SortMode.values()) {
            if (id == menuIdFor(sortMode)) {
                menuItem.setChecked(true);
                viewModel.sortBy(sortMode);
                return true;
            }
        }
        return false;
    }

    private void logOut() {
        viewModel.logOut();
        Transitions.backward(this, new Intent(this, LoginActivity.class));
        finish();
    }

    private void openAlertSettings() {
        Transitions.forward(this, new Intent(this, AlertSettingsActivity.class));
    }

    // ---------------------------------------------------------------- showing the inventory

    private void showContent(GridContent content) {
        adapter.submitList(content.cards, () -> scrollToNewItem(content.cards));
        String count = getResources().getQuantityString(
                R.plurals.summary_items, content.total, content.total);
        summary.setText(getString(R.string.summary_fmt, count, content.low, content.out));

        boolean nothingToShow = content.cards.isEmpty();
        emptyState.setVisibility(nothingToShow ? View.VISIBLE : View.GONE);
        grid.setVisibility(nothingToShow ? View.GONE : View.VISIBLE);
        // An empty grid means either no items at all or no items that match the search.
        boolean noMatches = content.total > 0;
        emptyTitle.setText(noMatches ? R.string.no_matches_title : R.string.empty_title);
        emptyBody.setText(noMatches ? R.string.no_matches_body : R.string.empty_body);
    }

    /** Brings a card into view the first time it appears. Newer items always have higher ids. */
    private void scrollToNewItem(List<Item> cards) {
        long newestId = newestIdShown;
        int newestPosition = RecyclerView.NO_POSITION;
        for (int i = 0; i < cards.size(); i++) {
            if (cards.get(i).id > newestId) {
                newestId = cards.get(i).id;
                newestPosition = i;
            }
        }
        boolean firstLoad = newestIdShown == NOTHING_SHOWN_YET;
        if (!firstLoad && newestPosition != RecyclerView.NO_POSITION) {
            grid.scrollToPosition(newestPosition);
        }
        newestIdShown = newestId;
    }

    private void showMessage(Event<String> event) {
        String message = event.takeOnce();
        if (message != null) {
            snackbar(message).show();
        }
    }

    /** A message bar that sits above the Add item button instead of covering it. */
    private Snackbar snackbar(String message) {
        return Snackbar.make(grid, message, Snackbar.LENGTH_LONG).setAnchorView(addButton);
    }

    // ---------------------------------------------------------------- card actions

    @Override
    public void onAdjust(Item item, int delta) {
        viewModel.adjustQuantity(item, delta);
    }

    @Override
    public void onEdit(Item item) {
        openEditor(item.id);
    }

    @Override
    public void onDelete(Item item) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.delete_confirm_title, item.name))
                .setMessage(R.string.delete_confirm_body)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> viewModel.delete(item.id))
                .show();
    }

    private void offerUndo(Event<Item> event) {
        Item item = event.takeOnce();
        if (item != null) {
            snackbar(getString(R.string.item_deleted, item.name))
                    .setAction(R.string.undo, v -> viewModel.undoDelete(item))
                    .setDuration(UNDO_MILLIS)
                    .show();
        }
    }

    // ---------------------------------------------------------------- add / edit screen

    private void openEditor(long itemId) {
        editor.launch(ItemEditActivity.intentFor(this, itemId),
                ActivityOptionsCompat.makeCustomAnimation(
                        this, R.anim.slide_in_right, R.anim.slide_out_left));
    }

    private void onEditorClosed(ActivityResult result) {
        Intent data = result.getData();
        if (result.getResultCode() != RESULT_OK || data == null) {
            return;
        }
        if (data.hasExtra(ItemEditActivity.EXTRA_DELETE_ID)) {
            // The delete happens here, not in the editor, because this screen shows the Undo button.
            viewModel.delete(data.getLongExtra(ItemEditActivity.EXTRA_DELETE_ID, 0));
        } else if (data.hasExtra(ItemEditActivity.EXTRA_ADDED_NAME)) {
            String name = data.getStringExtra(ItemEditActivity.EXTRA_ADDED_NAME);
            snackbar(getString(R.string.item_added, name)).show();
        }
    }
}
