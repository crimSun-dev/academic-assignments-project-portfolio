package com.dravenchen.stocktap.ui;

import static org.junit.Assert.assertEquals;

import com.dravenchen.stocktap.data.Item;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class GridContentTest {

    private final List<Item> inventory = Arrays.asList(
            item(1, "tape", "PT-220", 5, 8),
            item(2, "Box cutter", "BC-100", 24, 6),
            item(3, "Wrap", null, 0, 4));

    private static Item item(long id, String name, String sku, int quantity, int lowStockLevel) {
        Item item = new Item();
        item.id = id;
        item.name = name;
        item.sku = sku;
        item.quantity = quantity;
        item.lowStockLevel = lowStockLevel;
        return item;
    }

    private String namesFor(String query, SortMode sortMode) {
        return new GridContent(inventory, query, sortMode).cards.stream()
                .map(item -> item.name).collect(Collectors.joining(","));
    }

    @Test
    public void sortsEachWay() {
        assertEquals("tape,Box cutter,Wrap", namesFor("", SortMode.ORDER_ADDED));
        assertEquals("Wrap,tape,Box cutter", namesFor("", SortMode.EMPTY_FIRST));
        assertEquals("Box cutter,tape,Wrap", namesFor("", SortMode.NAME));
    }

    @Test
    public void searchesNameAndSkuInAnyCase() {
        assertEquals("tape", namesFor(" TAPE ", SortMode.NAME));
        assertEquals("Box cutter", namesFor("bc-1", SortMode.NAME));
        assertEquals("", namesFor("nothing", SortMode.NAME));
    }

    @Test
    public void totalsCoverTheWholeInventoryEvenDuringASearch() {
        GridContent content = new GridContent(inventory, "box", SortMode.NAME);
        assertEquals(3, content.total);
        assertEquals(1, content.low);
        assertEquals(1, content.out);
    }
}
