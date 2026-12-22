# StockTap: CS 360 Project Three (Option 1, Inventory App)

Draven Chen. Java, XML layouts, Material 3, Room over SQLite. Runs on Android 8.0 (API 26) and newer, targets Android 17 (API 37).

## Try it

1. Open the `StockTap` folder in Android Studio, let Gradle sync, and run it on an emulator.
2. Tap **Create Account**, then enter a username and a password of at least 8 characters. The database starts empty, so there is no built-in login.
3. Alert Settings opens once after a first login. Turn on an alert, answer the SMS prompt, and enter a phone number. Any number works on an emulator.
4. Tap **Add item**, save an item with a quantity of 1, then tap minus. The card turns OUT, and one text is sent if you allowed SMS.

Texts the app sends on an emulator show up in the emulator's own Messages app.

## Where each requirement lives

| Requirement | Code |
|---|---|
| Log in | `ui/LoginActivity` → `auth/UserRepository` → `users` table |
| Create a login | `ui/SignUpActivity` → `auth/CredentialRules`, `auth/UserRepository` → `users` table |
| Create, read, update, delete items | `ui/InventoryActivity`, `ui/ItemEditActivity` → `data/InventoryRepository` → `items` table |
| Grid of all items | `ui/InventoryAdapter` in a `RecyclerView` with a `GridLayoutManager` |
| SMS permission and alerts | `ui/AlertSettingsActivity`, `alerts/StockAlertNotifier`, `alerts/SmsSender` |
| Data survives closing the app | `data/AppDatabase`, a SQLite file on the phone |

Activities only show data and pass along taps. ViewModels hold screen state. Repositories hold the rules. All database, password and alert work runs on one background thread.

## Database

| Table | Holds |
|---|---|
| `users` | Username (unique), salted PBKDF2 password hash, created date |
| `items` | Name, SKU (unique if given), quantity, low-stock level, location, who changed it last and when |
| `alert_settings` | Each user's two alert switches and phone number |

Items are shared by everyone who logs in on the phone. Alert settings belong to one user.

## SMS behavior

- The app asks for `SEND_SMS` only when the user turns on an alert or sends a test text.
- **Allowed:** one text when an item runs out, and one when it drops to its low-stock level. It does not text again until the item is restocked and drops again.
- **Denied:** both switches turn off, no alert is sent, and everything else works. A button opens the phone's settings in case the user changes their mind.
- **Installing the APK from a downloaded file:** Android 17 blocks the SMS permission for apps installed this way ("App was denied access to SMS"). To allow it, tap **Change in phone settings**, open the ⋮ menu, choose **Allow restricted settings**, then go back and turn the alert on again. Running from Android Studio or installing with `adb` avoids this.

## Changes since Projects One and Two

- Creating an account has its own screen, as the Project Two feedback suggested. It shows the username and password rules, asks for the password twice, and refuses a username that is already taken.
- Tapping a card opens a form that edits everything about the item, including its name. New items use the same form.
- Alert settings can be opened any time from the ⋮ menu on the inventory screen.
- Sample items are gone. Logins and items now come from the database.
- Alert settings moved from SharedPreferences to the database, because the Project Three guidelines say the database should hold what the app needs.
- When SMS is denied the app sends nothing. Project One proposed a regular notification instead, but the Project Two guidelines ruled that out.
- The toolbar menu had white text on a near-white background. It is now dark on white.

## Tests

- `gradlew testDebugUnitTest`: stock levels, form checks, search and sort, username and password rules, password hashing, phone numbers.
- `gradlew connectedDebugAndroidTest` (needs an emulator): logins, counts, SKUs, undo and alerts against a real SQLite database.
