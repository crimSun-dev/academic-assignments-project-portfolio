package com.dravenchen.stocktap.ui;

import com.dravenchen.stocktap.data.Item;
import com.dravenchen.stocktap.data.StockLevel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Everything the inventory screen shows: the visible cards, and totals for the whole inventory. */
class GridContent {

    final List<Item> cards = new ArrayList<>();
    final int total;
    final int low;
    final int out;

    /** Keeps the items whose name or SKU contains {@code query}, in the chosen order. */
    GridContent(List<Item> inventory, String query, SortMode sortMode) {
        String wanted = query.trim().toLowerCase(Locale.getDefault());
        int lowCount = 0;
        int outCount = 0;
        for (Item item : inventory) {
            StockLevel level = item.stockLevel();
            if (level == StockLevel.LOW) {
                lowCount++;
            } else if (level == StockLevel.OUT) {
                outCount++;
            }
            if (contains(item.name, wanted) || contains(item.sku, wanted)) {
                cards.add(item);
            }
        }
        cards.sort(sortMode.comparator);
        total = inventory.size();
        low = lowCount;
        out = outCount;
    }

    private static boolean contains(String text, String wanted) {
        return text != null && text.toLowerCase(Locale.getDefault()).contains(wanted);
    }
}
