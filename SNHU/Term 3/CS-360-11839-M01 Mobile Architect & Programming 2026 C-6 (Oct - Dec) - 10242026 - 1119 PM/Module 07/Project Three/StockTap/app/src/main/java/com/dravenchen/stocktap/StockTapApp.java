package com.dravenchen.stocktap;

import android.app.Application;

import com.dravenchen.stocktap.alerts.SmsSender;
import com.dravenchen.stocktap.alerts.StockAlertNotifier;
import com.dravenchen.stocktap.auth.SessionManager;
import com.dravenchen.stocktap.auth.UserRepository;
import com.dravenchen.stocktap.data.AppDatabase;
import com.dravenchen.stocktap.data.InventoryRepository;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/** Builds the objects every screen shares, once, when the app starts. */
public class StockTapApp extends Application {

    /**
     * All database, hashing and SMS work runs here, off the main thread. A single thread also
     * keeps changes in the order the user made them.
     */
    private final Executor background = Executors.newSingleThreadExecutor();

    private AppDatabase database;
    private SessionManager session;
    private UserRepository users;
    private InventoryRepository inventory;
    private StockAlertNotifier alertNotifier;
    private SmsSender smsSender;

    @Override
    public void onCreate() {
        super.onCreate();
        database = AppDatabase.open(this);
        session = new SessionManager(this);
        users = new UserRepository(database.users(), session);
        smsSender = new SmsSender(this);
        alertNotifier = new StockAlertNotifier(this, database.alertSettings(), smsSender);
        inventory = new InventoryRepository(database, alertNotifier);
    }

    public Executor background() {
        return background;
    }

    public AppDatabase database() {
        return database;
    }

    public SessionManager session() {
        return session;
    }

    public UserRepository users() {
        return users;
    }

    public InventoryRepository inventory() {
        return inventory;
    }

    public StockAlertNotifier alertNotifier() {
        return alertNotifier;
    }

    public SmsSender smsSender() {
        return smsSender;
    }
}
