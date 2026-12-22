package com.dravenchen.stocktap.auth;

/** How a login or Create Account attempt ended. */
public enum AuthResult {
    SUCCESS,
    USER_NOT_FOUND,
    WRONG_PASSWORD,
    USERNAME_TAKEN
}
