package com.dravenchen.stocktap.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ItemFormTest {

    @Test
    public void cleansUpWhatWasTyped() {
        Item item = new Item();
        new ItemForm("  Box cutter ", " bc-100 ", "24", "6", " Aisle 1 ").copyTo(item);
        assertEquals("Box cutter", item.name);
        assertEquals("BC-100", item.sku);
        assertEquals(24, item.quantity);
        assertEquals(6, item.lowStockLevel);
        assertEquals("Aisle 1", item.location);
    }

    @Test
    public void optionalFieldsMayBeBlank() {
        ItemForm form = new ItemForm("Tape", "", "0", "", "");
        Item item = new Item();
        form.copyTo(item);
        assertTrue(form.isValid());
        assertNull(item.sku);
        assertEquals(0, item.lowStockLevel);
    }

    @Test
    public void rejectsMissingOrUnusableRequiredFields() {
        assertFalse(new ItemForm("  ", "", "1", "", "").isValid());
        assertFalse(new ItemForm("Tape", "", "", "", "").isValid());
        assertFalse(new ItemForm("Tape", "", "-1", "", "").isValid());
        assertFalse(new ItemForm("Tape", "", "1000000", "", "").isValid());
        assertFalse(new ItemForm("Tape", "", "1", "x", "").isValid());
    }
}
