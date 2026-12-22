package com.dravenchen.stocktap.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class StockChangeTest {

    private static boolean needsAlert(int before, int after, int lowStockLevel) {
        Item item = new Item();
        item.quantity = after;
        item.lowStockLevel = lowStockLevel;
        return new StockChange(item, StockLevel.of(before, lowStockLevel)).needsAlert();
    }

    @Test
    public void levelDependsOnCountAndLowStockLevel() {
        assertEquals(StockLevel.OUT, StockLevel.of(0, 5));
        assertEquals(StockLevel.LOW, StockLevel.of(5, 5));
        assertEquals(StockLevel.IN_STOCK, StockLevel.of(6, 5));
        assertEquals("0 turns the low warning off", StockLevel.IN_STOCK, StockLevel.of(1, 0));
    }

    @Test
    public void alertsWhenCrossingIntoAWorseLevel() {
        assertTrue(needsAlert(6, 5, 5));
        assertTrue(needsAlert(1, 0, 5));
        assertTrue(needsAlert(1, 0, 0));
    }

    @Test
    public void staysQuietInsideALevelAndWhenRestocking() {
        assertFalse(needsAlert(5, 4, 5));
        assertFalse(needsAlert(0, 0, 5));
        assertFalse(needsAlert(0, 3, 5));
        assertFalse(needsAlert(3, 9, 5));
    }
}
