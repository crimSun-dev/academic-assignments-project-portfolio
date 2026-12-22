package com.dravenchen.stocktap.ui;

import com.dravenchen.stocktap.data.Item;

import java.util.Comparator;

/** The orders offered in the grid's Sort menu. */
enum SortMode {
    ORDER_ADDED(Comparator.comparingLong(item -> item.id)),
    EMPTY_FIRST(Comparator.comparing(Item::stockLevel)),
    NAME(Comparator.comparing(item -> item.name, String.CASE_INSENSITIVE_ORDER));

    final Comparator<Item> comparator;

    SortMode(Comparator<Item> comparator) {
        this.comparator = comparator;
    }
}
