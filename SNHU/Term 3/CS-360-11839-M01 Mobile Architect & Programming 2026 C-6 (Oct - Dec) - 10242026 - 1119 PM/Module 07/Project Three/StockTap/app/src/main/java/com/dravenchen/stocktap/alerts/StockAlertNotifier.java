package com.dravenchen.stocktap.alerts;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.dravenchen.stocktap.Event;
import com.dravenchen.stocktap.R;
import com.dravenchen.stocktap.data.AlertSettings;
import com.dravenchen.stocktap.data.AlertSettingsDao;
import com.dravenchen.stocktap.data.InventoryRepository;
import com.dravenchen.stocktap.data.Item;
import com.dravenchen.stocktap.data.StockChange;
import com.dravenchen.stocktap.data.StockLevel;

/**
 * Decides whether a stock change deserves a text and sends it. If the user has not turned the
 * alert on, or has denied the SMS permission, nothing happens and the app carries on as normal.
 */
public class StockAlertNotifier implements InventoryRepository.StockChangeListener {

    private final Context context;
    private final AlertSettingsDao settingsDao;
    private final SmsSender sms;
    private final MutableLiveData<Event<String>> notices = new MutableLiveData<>();

    public StockAlertNotifier(Context context, AlertSettingsDao settingsDao, SmsSender sms) {
        this.context = context;
        this.settingsDao = settingsDao;
        this.sms = sms;
    }

    /** Short messages for the grid to show after an alert was sent or could not be sent. */
    public LiveData<Event<String>> notices() {
        return notices;
    }

    @Override
    public void onStockChanged(StockChange change, long userId) {
        if (!change.needsAlert() || !sms.hasPermission()) {
            return;
        }
        Item item = change.item;
        AlertSettings settings = settingsDao.findByUser(userId);
        if (settings == null || !settings.wantsAlertFor(item.stockLevel())) {
            return;
        }
        if (!SmsSender.isValidPhone(settings.phone)) {
            notices.postValue(new Event<>(context.getString(R.string.alert_no_phone)));
            return;
        }
        boolean sent = sms.send(settings.phone, messageFor(item));
        notices.postValue(new Event<>(context.getString(
                sent ? R.string.alert_sending : R.string.alert_failed, item.name)));
    }

    private String messageFor(Item item) {
        return item.stockLevel() == StockLevel.OUT
                ? context.getString(R.string.alert_out_msg, item.name)
                : context.getString(R.string.alert_low_msg, item.name, item.quantity);
    }
}
