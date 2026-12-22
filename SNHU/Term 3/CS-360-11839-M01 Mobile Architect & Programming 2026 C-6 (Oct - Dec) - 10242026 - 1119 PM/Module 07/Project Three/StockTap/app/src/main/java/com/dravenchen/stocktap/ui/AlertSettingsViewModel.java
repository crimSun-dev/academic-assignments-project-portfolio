package com.dravenchen.stocktap.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.dravenchen.stocktap.StockTapApp;
import com.dravenchen.stocktap.alerts.SmsSender;
import com.dravenchen.stocktap.data.AlertSettings;
import com.dravenchen.stocktap.data.AlertSettingsDao;

/** Loads and saves the logged-in user's alert settings. */
public class AlertSettingsViewModel extends AndroidViewModel {

    private final StockTapApp app;
    private final AlertSettingsDao settingsDao;
    private final long userId;
    private final MutableLiveData<AlertSettings> settings = new MutableLiveData<>();

    public AlertSettingsViewModel(@NonNull Application application) {
        super(application);
        app = (StockTapApp) application;
        settingsDao = app.database().alertSettings();
        userId = app.session().userId();
        app.background().execute(() -> {
            AlertSettings stored = settingsDao.findByUser(userId);
            settings.postValue(stored == null ? new AlertSettings() : stored);
        });
    }

    LiveData<AlertSettings> settings() {
        return settings;
    }

    SmsSender smsSender() {
        return app.smsSender();
    }

    void save(boolean outOfStockOn, boolean lowStockOn, String phone) {
        AlertSettings updated = new AlertSettings();
        updated.userId = userId;
        updated.outOfStockOn = outOfStockOn;
        updated.lowStockOn = lowStockOn;
        updated.phone = phone.trim();
        app.background().execute(() -> settingsDao.save(updated));
    }
}
