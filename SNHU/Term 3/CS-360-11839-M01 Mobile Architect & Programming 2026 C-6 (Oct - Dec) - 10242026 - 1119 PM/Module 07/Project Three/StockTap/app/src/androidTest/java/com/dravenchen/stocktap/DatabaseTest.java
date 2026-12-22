package com.dravenchen.stocktap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;

import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.dravenchen.stocktap.alerts.SmsSender;
import com.dravenchen.stocktap.alerts.StockAlertNotifier;
import com.dravenchen.stocktap.auth.AuthResult;
import com.dravenchen.stocktap.auth.SessionManager;
import com.dravenchen.stocktap.auth.UserRepository;
import com.dravenchen.stocktap.data.AlertSettings;
import com.dravenchen.stocktap.data.AppDatabase;
import com.dravenchen.stocktap.data.InventoryRepository;
import com.dravenchen.stocktap.data.Item;
import com.dravenchen.stocktap.data.ItemForm;
import com.dravenchen.stocktap.data.User;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Runs the login, inventory and alert rules against a real (in-memory) SQLite database. */
@RunWith(AndroidJUnit4.class)
public class DatabaseTest {

    /** Records texts instead of sending them, and lets a test choose the permission answer. */
    private static class FakeSmsSender extends SmsSender {
        boolean allowed = true;
        final List<String> sent = new ArrayList<>();

        FakeSmsSender(Context context) {
            super(context);
        }

        @Override
        public boolean hasPermission() {
            return allowed;
        }

        @Override
        public boolean send(String phone, String message) {
            sent.add(message);
            return true;
        }
    }

    /** Keeps the tests from logging the real app in or out. */
    private static class FakeSession extends SessionManager {
        FakeSession(Context context) {
            super(context);
        }

        @Override
        public void start(long userId) {}
    }

    private AppDatabase db;
    private FakeSmsSender sms;
    private InventoryRepository inventory;
    private UserRepository users;
    private long userId;

    @Before
    public void setUp() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .addCallback(new AppDatabase.NegativeCountGuard())
                .build();
        sms = new FakeSmsSender(context);
        inventory = new InventoryRepository(
                db, new StockAlertNotifier(context, db.alertSettings(), sms));
        users = new UserRepository(db.users(), new FakeSession(context));

        User user = new User();
        user.username = "tester";
        userId = db.users().insert(user);
        saveAlertSettings(true, true);
    }

    @After
    public void tearDown() {
        db.close();
    }

    private void saveAlertSettings(boolean outOn, boolean lowOn) {
        AlertSettings settings = new AlertSettings();
        settings.userId = userId;
        settings.outOfStockOn = outOn;
        settings.lowStockOn = lowOn;
        settings.phone = "5554";
        db.alertSettings().save(settings);
    }

    private Item insertItem(String sku, int quantity, int lowStockLevel) {
        Item item = new Item();
        item.name = "Tape";
        item.sku = sku;
        item.quantity = quantity;
        item.lowStockLevel = lowStockLevel;
        item.id = db.items().insert(item);
        return item;
    }

    private static ItemForm form(String sku, String quantity) {
        return new ItemForm("Tape", sku, quantity, "", "");
    }

    @Test
    public void createsAccountsAndChecksLogins() {
        assertEquals(AuthResult.USER_NOT_FOUND, users.logIn("draven", "warehouse1"));
        assertEquals(AuthResult.SUCCESS, users.createAccount(" Draven ", "warehouse1"));
        assertEquals(AuthResult.USERNAME_TAKEN, users.createAccount("draven", "different1"));
        assertEquals(AuthResult.WRONG_PASSWORD, users.logIn("draven", "different1"));
        assertEquals(AuthResult.SUCCESS, users.logIn("DRAVEN", "warehouse1"));
        assertNotEquals("warehouse1", db.users().findByUsername("draven").passwordHash);
    }

    @Test
    public void countNeverGoesBelowZero() {
        Item item = insertItem(null, 1, 0);
        inventory.adjustQuantity(item.id, -1, userId);
        inventory.adjustQuantity(item.id, -1, userId);
        assertEquals(0, db.items().findById(item.id).quantity);

        item.quantity = -1;
        assertThrows(SQLiteConstraintException.class, () -> db.items().update(item));
    }

    @Test
    public void eachStockoutSendsOneText() {
        Item item = insertItem(null, 1, 0);
        inventory.adjustQuantity(item.id, -1, userId);
        inventory.adjustQuantity(item.id, -1, userId);
        assertEquals(Collections.singletonList("StockTap: Tape is out of stock."), sms.sent);

        inventory.adjustQuantity(item.id, +1, userId);
        inventory.save(item.id, form("", "0"), userId);
        assertEquals("restocking and running out again is a new stockout", 2, sms.sent.size());
    }

    @Test
    public void lowStockSendsItsOwnText() {
        Item item = insertItem(null, 3, 2);
        inventory.adjustQuantity(item.id, -1, userId);
        inventory.adjustQuantity(item.id, -1, userId);
        inventory.adjustQuantity(item.id, -1, userId);
        assertEquals(Arrays.asList(
                "StockTap: Tape is running low. Count now: 2.",
                "StockTap: Tape is out of stock."), sms.sent);
    }

    @Test
    public void deniedPermissionSendsNothingButStillSavesTheCount() {
        sms.allowed = false;
        Item item = insertItem(null, 1, 0);
        inventory.adjustQuantity(item.id, -1, userId);
        assertEquals(0, db.items().findById(item.id).quantity);
        assertTrue(sms.sent.isEmpty());
    }

    @Test
    public void alertsThatAreSwitchedOffSendNothing() {
        saveAlertSettings(false, false);
        Item item = insertItem(null, 1, 0);
        inventory.adjustQuantity(item.id, -1, userId);
        assertTrue(sms.sent.isEmpty());
    }

    @Test
    public void rejectsADuplicateSkuButAllowsManyBlankOnes() {
        insertItem("PT-220", 5, 0);
        assertFalse(inventory.save(InventoryRepository.NEW_ITEM_ID, form("pt-220", "1"), userId));
        assertTrue(inventory.save(InventoryRepository.NEW_ITEM_ID, form("", "1"), userId));
        assertTrue(inventory.save(InventoryRepository.NEW_ITEM_ID, form("", "1"), userId));
    }

    @Test
    public void undoRestoresADeletedItemUnlessItsSkuWasReused() {
        Item item = insertItem("PT-220", 5, 0);
        inventory.delete(item);
        assertNull(db.items().findById(item.id));
        assertTrue(inventory.restore(item));
        assertEquals(5, db.items().findById(item.id).quantity);

        inventory.delete(item);
        insertItem("PT-220", 1, 0);
        assertFalse(inventory.restore(item));
    }

    @Test
    public void recordsWhoChangedAnItem() {
        Item item = insertItem(null, 1, 0);
        inventory.adjustQuantity(item.id, +1, userId);
        assertEquals("tester", inventory.findLastEditor(inventory.findItem(item.id)));
    }
}
