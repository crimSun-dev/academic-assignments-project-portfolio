package com.dravenchen.stocktap.auth;

import android.database.sqlite.SQLiteConstraintException;

import com.dravenchen.stocktap.data.User;
import com.dravenchen.stocktap.data.UserDao;

import java.util.Locale;

/** Creates accounts and checks logins against the users table. Call from a background thread. */
public class UserRepository {

    private final UserDao users;
    private final SessionManager session;

    public UserRepository(UserDao users, SessionManager session) {
        this.users = users;
        this.session = session;
    }

    /** Saves a new account and logs it in. */
    public AuthResult createAccount(String username, String password) {
        User user = new User();
        user.username = normalize(username);
        user.salt = PasswordHasher.newSalt();
        user.passwordHash = PasswordHasher.hash(password, user.salt);
        user.createdAt = System.currentTimeMillis();
        try {
            session.start(users.insert(user));
            return AuthResult.SUCCESS;
        } catch (SQLiteConstraintException e) {
            // The UNIQUE index on username is the only constraint this insert can break.
            return AuthResult.USERNAME_TAKEN;
        }
    }

    /** Logs in an existing account if the password is right. */
    public AuthResult logIn(String username, String password) {
        User user = users.findByUsername(normalize(username));
        if (user == null) {
            return AuthResult.USER_NOT_FOUND;
        }
        if (!PasswordHasher.matches(password, user.salt, user.passwordHash)) {
            return AuthResult.WRONG_PASSWORD;
        }
        session.start(user.id);
        return AuthResult.SUCCESS;
    }

    private static String normalize(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }
}
