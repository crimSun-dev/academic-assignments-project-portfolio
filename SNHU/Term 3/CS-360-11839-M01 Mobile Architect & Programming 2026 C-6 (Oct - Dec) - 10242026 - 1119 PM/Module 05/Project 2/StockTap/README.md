# StockTap — CS 360 Project Two (Option 1: Inventory App)

Draven Chen · UI for the app proposed in Project One. Java, XML layouts, Material 3, min SDK 26.

Project Two is the user interface only. Items and logins are sample data kept in memory;
Project Three connects these screens to the Room database described in the proposal.

## Screens (proposal Figure 2)

| Screen | Layout | What it shows |
|---|---|---|
| Login / Create Account | `activity_login.xml` (+ landscape version) | Username, password (shown as dots, with a show/hide toggle), Log In, Create Account, inline errors |
| Inventory grid (home) | `activity_inventory.xml`, `item_card.xml` | One labeled card per item with −/+ and a delete button; summary bar; Search and Sort in the toolbar; Add item button; empty and "No matches" states |
| Add / Edit Item | `activity_item_edit.xml` | Name, SKU, quantity, low-stock level, location; Save disabled until required fields are filled; duplicate-SKU error; "Discard changes?" on Back; Delete only when editing |
| Alert Settings | `activity_alert_settings.xml` | Out-of-stock and low-stock text switches, phone number, permission status, Send test text. Opens once automatically after the first login. |

## SMS notifications

- The manifest declares the `android.hardware.telephony` feature and the `SEND_SMS` permission.
- The app checks the permission before any text is sent and asks only when the user turns an alert on.
- **If the user allows it:** one text is sent when an item's count reaches zero, and one when it drops to its low-stock level.
- **If the user denies it:** both switches turn off, the screen explains that texts are off, the rest of the app keeps working, and **no notifications are sent**.

The Project One proposal mentioned falling back to a regular notification when SMS is denied.
The Project Two guidelines say the app should not provide any notifications in that case, so the app follows the guidelines.

## Visual hierarchy

- **Focus order:** each form moves top to bottom (keyboard Next/Done and `nextFocusDown`), ending on the primary button.
- **Grouping:** related fields share a card or a labeled section (What it is / Stock / Where it is).
- **Transitions:** every forward step slides in from the right; every step back slides out to the right.
- **Status never relies on color alone:** each card also says IN STOCK, LOW, or OUT.

## Opening the project

Open the `StockTap` folder in Android Studio and let Gradle sync. The first sync may download the
Java toolchain named in `gradle/gradle-daemon-jvm.properties`.
