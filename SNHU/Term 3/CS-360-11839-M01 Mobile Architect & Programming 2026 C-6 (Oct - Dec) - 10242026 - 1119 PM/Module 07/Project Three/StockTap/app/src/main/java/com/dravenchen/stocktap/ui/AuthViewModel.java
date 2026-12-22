package com.dravenchen.stocktap.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.dravenchen.stocktap.Event;
import com.dravenchen.stocktap.StockTapApp;
import com.dravenchen.stocktap.auth.AuthResult;

import java.util.function.Supplier;

/** Runs login and sign-up attempts in the background. The Login and Create account screens share it. */
public class AuthViewModel extends AndroidViewModel {

    private final StockTapApp app;
    private final MutableLiveData<Boolean> busy = new MutableLiveData<>(false);
    private final MutableLiveData<Event<AuthResult>> result = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        app = (StockTapApp) application;
    }

    /** True while an attempt is being checked. */
    LiveData<Boolean> busy() {
        return busy;
    }

    LiveData<Event<AuthResult>> result() {
        return result;
    }

    boolean isLoggedIn() {
        return app.session().isLoggedIn();
    }

    void logIn(String username, String password) {
        attempt(() -> app.users().logIn(username, password));
    }

    void createAccount(String username, String password) {
        attempt(() -> app.users().createAccount(username, password));
    }

    private void attempt(Supplier<AuthResult> action) {
        if (Boolean.TRUE.equals(busy.getValue())) {
            return; // ignore a second tap while the first is still being checked
        }
        busy.setValue(true);
        app.background().execute(() -> {
            result.postValue(new Event<>(action.get()));
            busy.postValue(false);
        });
    }
}
