# ContactDatabase — Android Persistence Coursework

A complete Java-only Android application that stores contacts locally in SQLite. It supports create, read, update, and delete operations, five selectable avatar resources, a `DatePickerDialog`, validation, and an AndroidX `RecyclerView`.

## Android Studio setup

This repository is already a complete Android Studio project. To run it:

1. Open Android Studio and select **Open**.
2. Choose the `ContactDatabase` folder (the folder containing `settings.gradle.kts`).
3. Allow Android Studio to use its embedded JDK and finish the Gradle sync.
4. If prompted, install Android SDK 36.1 and accept its licenses through **Tools > SDK Manager**.
5. Create or select an emulator in **Tools > Device Manager**. Android 7.0/API 24 or newer is supported.
6. Select the `app` run configuration and press **Run**.

To recreate it manually, select **Empty Views Activity**, choose **Java**, package `com.example.contactdatabase`, and Minimum SDK 24. Copy each file into its matching path under `app/src/main`. The project uses Kotlin DSL Gradle files, but all application source code is Java.

## Project files

- Java classes: `app/src/main/java/com/example/contactdatabase/`
- Screen/item layouts: `app/src/main/res/layout/`
- strings, colors, dimensions, styles, and theme: `app/src/main/res/values/`
- icons and five avatar PNGs: `app/src/main/res/drawable/`
- activity declarations: `app/src/main/AndroidManifest.xml`
- dependency declarations: `gradle/libs.versions.toml` and `app/build.gradle.kts`

The required dependencies are AndroidX AppCompat, RecyclerView, ConstraintLayout, Activity, and Material Components. They are declared in the version catalog and referenced with `implementation(libs...)` in the app module. Press **Sync Project with Gradle Files** after changing either Gradle file.

If replacing the supplied portraits, place five PNG files in `app/src/main/res/drawable/` with the exact names `avatar_1.png` through `avatar_5.png`. `AvatarUtils` falls back to `ic_default_avatar` if a stored drawable name cannot be resolved.

## Required demonstration

Create these contacts using the date picker and corresponding avatars:

| Name | Date of birth | Email | Avatar |
|---|---|---|---|
| Sandy | 15/04/1988 | sandy@greenwich.com | avatar_1 |
| Markus Wolf | 01/04/2010 | mark@greenwich.ac.uk | avatar_2 |
| Tuan Nguyen | 01/06/2021 | tuan@greenwich.ac.uk | avatar_3 |

Press **View Contacts**. All three records should appear alphabetically in the RecyclerView with their saved portraits. Tap a card to edit it. Tap its trash icon and confirm to delete it. Use **Go Back — Add Another Contact** to return to the entry form.

## Test guide

1. **Create and validation:** Try saving with each field empty. Then enter an invalid address such as `student@` and confirm the error appears. Valid records should produce a success toast and clear the form.
2. **Date picker:** Tap Date of Birth. Confirm a calendar opens, future dates are disabled, and the result uses `dd/MM/yyyy`.
3. **Avatar selection:** Tap each portrait and confirm only the selected portrait has the teal, thicker outline. Save contacts with different avatars.
4. **RecyclerView and empty state:** Open View Contacts before saving data to see the empty message. After saving, confirm it is replaced by scrollable contact cards.
5. **SQLite persistence:** Save records, close the app completely, and launch it again. Open View Contacts; the records and avatar choices must still be present because the screen reloads from `contacts.db` in `onResume()`.
6. **Update:** Tap a contact, change its details or avatar, press Update Contact, and verify the list refreshes.
7. **Delete:** Tap the trash icon, cancel once, then repeat and confirm. Verify the item disappears immediately.

## Implementation explanation

### 1. Application architecture

`MainActivity` owns contact entry and edit mode. `ContactListActivity` loads persisted records. `ContactAdapter` binds model data to RecyclerView cards. `Contact` is a simple Java model, while `DatabaseHelper` contains SQLite operations. `AvatarUtils` centralizes explicit, compile-time-safe resource-name mapping and fallback behavior.

### 2. SQLite persistence

`DatabaseHelper` extends `SQLiteOpenHelper` and creates `contacts.db`. Its `contacts` table contains an auto-incrementing ID plus non-null name, date of birth, email, and avatar-name columns. Insert/update operations use `ContentValues`; reads use a safely closed `Cursor`; deletion uses an ID selection argument. SQLite remains on the device after the process is closed.

### 3. Avatar persistence

Only a small name such as `avatar_2` is stored in SQLite. This is clearer and substantially smaller than duplicating packaged bitmap bytes as BLOBs. The name resolves to a drawable when binding, with a vector fallback if an asset is unavailable.

### 4. Input validation

The form trims values, rejects missing name/date/email, checks email using `Patterns.EMAIL_ADDRESS`, and always maintains one selected avatar. Invalid data never reaches `insertContact()` or `updateContact()`.

### 5. RecyclerView

`ContactListActivity` uses `LinearLayoutManager`. The adapter's nested `ViewHolder` binds the portrait, name, formatted birth date, and email. Records are freshly queried in `onResume()`, so edits and persisted data are immediately reflected.

### 6. Android resource usage

Visible text is in `strings.xml`; the indigo/teal palette is in `colors.xml`; spacing is in `dimens.xml`; reusable typography, cards, inputs, buttons, and avatar states are in `styles.xml`; application styling is in `themes.xml`. Drawable icons and portraits are local resources, and no Internet permission is declared.

### 7. Additional features

Complete CRUD is included. Tapping a card reuses `MainActivity` in edit mode. Deletion requires an `AlertDialog` confirmation. A descriptive empty state is shown when the database contains no contacts.

## Submission checklist

- [x] Java application source only (no Kotlin source)
- [x] Android Studio/AndroidX project
- [x] Local SQLite persistence and Contact model
- [x] Name, date of birth, email, and ID
- [x] Five selectable avatars with a visible selected state
- [x] DatePicker and email validation
- [x] Save and view contacts
- [x] RecyclerView with persisted avatars
- [x] Data retained after application restart
- [x] strings, colors, dimensions, styles, themes, and drawables
- [x] Empty state and input validation
- [x] Professional resource-driven UI
- [x] Edit, confirmed delete, and full CRUD
- [x] Complete source and setup/test instructions

## Build verification

From the project root, run `gradlew.bat assembleDebug`. The generated debug APK is `app/build/outputs/apk/debug/app-debug.apk`.
