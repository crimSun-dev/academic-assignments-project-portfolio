package com.dravenchen.stocktap;

import androidx.annotation.Nullable;

/**
 * Wraps something that should happen once, such as showing a message. LiveData repeats its last
 * value after a rotation, and without this wrapper the message would appear a second time.
 */
public class Event<T> {

    private final T content;
    private boolean handled = false;

    public Event(T content) {
        this.content = content;
    }

    /** Returns the content the first time it is called, and null after that. */
    @Nullable
    public T takeOnce() {
        if (handled) {
            return null;
        }
        handled = true;
        return content;
    }
}
