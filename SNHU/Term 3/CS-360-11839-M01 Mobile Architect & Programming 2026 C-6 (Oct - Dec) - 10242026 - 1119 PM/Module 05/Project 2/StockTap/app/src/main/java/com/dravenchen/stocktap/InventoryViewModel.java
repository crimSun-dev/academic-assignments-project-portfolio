package com.dravenchen.stocktap;

import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the grid's state so rotating the phone does not reset the list, search or sort.
 * Project Two uses sample rows; Project Three will load them from the Room database here.
 */
public class InventoryViewModel extends ViewModel {

    static final int SORT_DEFAULT = 0;
    static final int SORT_EMPTY_FIRST = 1;
    static final int SORT_NAME = 2;

    final List<Item> items = new ArrayList<>();
    String query = "";
    int sortMode = SORT_DEFAULT;

    public InventoryViewModel() {
        items.add(new Item("Box cutter", "BC-100", 24, 6, "Aisle 1, Bin A"));
        items.add(new Item("Packing tape", "PT-220", 5, 8, "Aisle 1, Bin C"));
        items.add(new Item("Pallet wrap", "PW-310", 0, 4, "Dock 2"));
        items.add(new Item("Shipping labels", "SL-450", 120, 30, "Aisle 3, Shelf 2"));
        items.add(new Item("Gloves (L)", "GL-502", 3, 10, "Aisle 4, Bin C"));
        items.add(new Item("Bubble mailer", "BM-615", 48, 12, "Aisle 2, Bin B"));
    }
}
