# LookBook: Code and Architecture Guide

**Purpose:** a study guide for understanding the complete Android project, its screens, local storage, image flow, dependencies, and build files.
**Package:** `com.example.lookbook`
**Language:** Java 11
**App module:** `app`

## 1. What the app does

LookBook is an offline fashion closet app. A user can browse clothing, add a photo from the camera or gallery, remove its background on-device, edit item details, assemble and save outfits, save a generated daily look as a favorite, and update a local profile. Screen transitions use explicit Android Intents. The visual style uses the supplied room background, rose/cream cards, custom vector icons, and the Jua typeface.

Accounts are stored locally in SQLite and verified on this device; there is no web server or cloud authentication. Each account has its own closet, outfits, profile, and preferences. Password recovery is not offered because a local-only app has no trusted way to verify ownership of an account. Try-on is not implemented.

## 2. Architecture at a glance

The app has four practical layers:

1. **Activities** are Android lifecycle components. Each major screen is a separate Activity declared in `AndroidManifest.xml`.
2. **Screen renderers** create that screen's controls and cards. Each Activity loads its corresponding XML shell and delegates to a `*Screen` class.
3. **Models and repositories** describe users, clothing and outfits, and provide account-scoped SQLite reads and writes.
4. **Resources and assets** supply XML layout roots, backgrounds, colors, font, icons, app name, theme, and provider rules.

`BaseLookBookActivity` holds common screen setup, navigation, shared state, and reusable view-building helpers. `LookBookDatabase` defines the database schema, while `WardrobeRepository` is the database access layer. UI classes do not write SQL directly.

### Java class modifiers used here

`abstract` marks a base class such as `BaseLookBookActivity` that is meant to be extended, not instantiated directly. `final` marks classes such as screen renderers and repositories that are not intended to have subclasses. `public` makes a class available outside this package; an unmodified class is package-private and remains an implementation detail of `com.example.lookbook`. The modifiers answer different questions: inheritance and access.

## 3. Screen map

| Activity | Layout resource | Renderer or role |
|---|---|---|
| `MainActivity` | `activity_main.xml` | Welcome screen and entry point |
| `LoginActivity` | `activity_login.xml` | `AccountScreen` in login mode |
| `SignUpActivity` | `activity_signup.xml` | `AccountScreen` in sign-up mode |
| `HomeActivity` | `activity_home.xml` | `HomeScreen`: generated daily look, heart, shuffle, category shortcuts |
| `ClosetActivity` | `activity_closet.xml` | `ClosetScreen`: item search, category filters and grid |
| `AddItemActivity` | `activity_add_item.xml` | Camera/gallery source dialog |
| `CaptureReviewActivity` | `activity_capture_review.xml` | `CaptureReviewScreen`: review photo and enter item fields |
| `ItemDetailActivity` | `activity_item_detail.xml` | `ItemDetailScreen`: view one closet item |
| `ItemEditActivity` | `activity_item_edit.xml` | `ItemEditScreen`: change item fields |
| `CreateOutfitActivity` | `activity_create_outfit.xml` | `OutfitBuilderScreen`: choose items, name/style and save |
| `OutfitDetailActivity` | `activity_outfit_detail.xml` | `OutfitDetailScreen`: show outfit pieces |
| `OutfitsActivity` | `activity_outfits.xml` | `SavedOutfitsScreen`: browse, edit and delete saved outfits |
| `ProfileActivity` | `activity_profile.xml` | `ProfileScreen`: Me page, statistics, preferences |
| `EditProfileActivity` | `activity_edit_profile.xml` | `ProfileEditScreen`: edit name, age and bio |

The non-welcome layouts are shared page shells: a `FrameLayout` holds the background and a content container. The renderer builds the interactive controls inside that container. The welcome screen has its own fully specified content layout. Repositories, models, image processors and reusable view helpers are ordinary Java classes, so they do not each need an XML layout.

## 4. Navigation with Intents

App navigation uses **explicit Intents**, which identify a destination Activity class. `BaseLookBookActivity.open(...)` centralizes common destinations. Detail pages receive stable IDs in Intent extras, then load the current record from the repository. This avoids passing large image bitmaps between Activities.

The shared extra names are `lookbook.item_id`, `lookbook.item_ids`, `lookbook.outfit_id`, `lookbook.cutout_path`, `lookbook.reset_builder`, and `lookbook.closet_category`. They carry an item ID, a list of item IDs, an outfit ID, a private image path, a builder reset flag, or a closet filter category. Home category cards pass their category to `ClosetActivity`, which applies and consumes that extra before rendering. Bottom tabs use `FLAG_ACTIVITY_CLEAR_TOP` and `FLAG_ACTIVITY_SINGLE_TOP`; when Android reuses an Activity, `onNewIntent` reloads saved data and redraws it.

Camera and gallery selection are system handoffs. AndroidX `ActivityResultContracts.TakePicture` and `GetContent` launch the system UI and return a result to registered callbacks. The camera receives a `FileProvider` URI; the gallery returns a content URI. These are handled with the Activity Result API, which provides the result callback while retaining the Intent-based system handoff.

## 5. Persistence: SQLite and SharedPreferences

### SQLite database

The app uses Android's built-in SQLite through `SQLiteOpenHelper`; it does not require an external database library or service. The database filename is `lookbook.db` and the current schema version is `2`.

| Table | Columns and role |
|---|---|
| `users` | `id` primary key, `name`, `age`, unique case-insensitive `email`, salted `password_hash`, `bio`, `avatar_path`, `notifications_enabled`. One row per local account and profile. |
| `items` | `id` primary key, `owner_id` foreign key, `category`, `name`, `image_path`, `placeholder_icon`, `color`, `brand`. One row per closet item owned by one account. |
| `outfits` | `id` primary key, `owner_id` foreign key, `name`, `style`. One row per saved look owned by one account. |
| `outfit_items` | `outfit_id`, `item_id`, and `position`. Joins outfits to their clothing and records display order. The pair is the primary key. Both foreign keys cascade on deletion. |

The many-to-many relationship is normalized: an outfit can contain several items and an item can be reused in several outfits. Both item and outfit rows reference their owner, and indexes support account/category filtering and item-to-outfit lookup. Foreign-key enforcement is enabled. Binary photos are **not** stored in SQLite. Each image stays in app-private files and the database stores its path.

Account values such as name, age, email, password hash, bio and avatar path are stored in the `users` table only. SharedPreferences is retained for small key/value state that does not need relational queries: `lookbook_session` stores the active user's ID and that user's selected daily-look item IDs; `lookbook` holds a one-time legacy migration marker and the old prototype JSON while it is imported. The active user ID is a session pointer, not a second copy of the account. This split keeps account/wardrobe records queryable in SQLite while keeping simple session state easy to read and update.

`LookBookDatabase.onCreate` creates the tables/indexes. `onUpgrade` from version 1 creates a legacy owner for existing rows, removes sample rows, and lets the first new account claim remaining personal wardrobe data. Future schema changes must increment `DATABASE_VERSION` and add a migration that preserves user data. `onConfigure` enables foreign keys before database operations.

### Repository operations

`WardrobeRepository.loadItems(userId)` and `loadOutfits(userId)` filter all reads by the signed-in account ID. Outfit reads also collect ordered item IDs from the join table. `save(userId, items, outfits)` rewrites only that account's rows inside a transaction. It inserts the owner ID on each row and then stores relationships only for items that still exist. If an insert fails, SQLite rolls the transaction back.

The current UI holds the signed-in account's records in Activity memory and calls `save()` after a change. The repository is the boundary between screen state and SQLite. New accounts start with no clothing and no outfits. There is no sample seeding code or bundled sample wardrobe.

### View the database in Android Studio

1. Run the app on a debuggable emulator or device and sign in so the database is created.
2. In Android Studio choose **View > Tool Windows > App Inspection**, then select the **Database Inspector** tab.
3. Select the LookBook app process and open `lookbook.db`. Select `users`, `items`, `outfits`, or `outfit_items` to inspect rows. Refresh after making changes in the app.
4. To export a copy, open **View > Tool Windows > Device Explorer**, navigate to `data/data/com.example.lookbook/databases/`, and use **Save As** on `lookbook.db`. Open that copy with a SQLite viewer such as DB Browser for SQLite.

The database belongs to this app installation on this device/emulator. App Inspection requires a debuggable build and a running process; the exported database is a snapshot. Passwords appear only as salted hash values in `users.password_hash`, not as readable passwords. To connect a new account's clothing rows to its account, check that each `items.owner_id` matches the `users.id`; outfits use the same pattern.

### One-time migration from the previous version

The previous prototype stored items/outfits as JSON in SharedPreferences and had no account rows. On account creation or first sign-in after upgrade, `migrateLegacyPreferences(userId)` imports personal records once and filters out sample IDs. Version 1 SQLite rows are assigned to a temporary legacy owner; the first account claims those rows. The one-time marker is kept in the old preference file.

### Profile preferences

`UserAccountRepository` stores and reads accounts and profile fields in the `users` table. Passwords are stored as PBKDF2-HMAC-SHA1 hashes with a random per-user salt; plaintext passwords are not saved. Only the active user ID is kept in SharedPreferences to retain the local sign-in session. Avatar bytes live in a private image file; SQLite stores only its path. The removed `ProfileRepository` and `UserProfileRepository` are replaced by this single SQLite account/profile repository. The login screen has no password recovery link: adding account recovery requires an email verification service or another trusted recovery mechanism, which this local-only app does not have.

### Favorites count

The home heart adds or removes a saved daily outfit row. Its ID begins with `daily_`; `WardrobeRepository.countFavorites()` counts these rows in the signed-in user's outfit list. The Me page displays this value. User-created outfits are included in the Outfits statistic and are not mislabeled as favorites.

## 6. Main user flows

### Create an account and sign in

1. Sign-up checks the required name, age, email format and password length. Email addresses are normalized to lowercase and must be unique.
2. `UserAccountRepository` makes a random salt and derives a PBKDF2 password hash before inserting the user and profile into `users`.
3. The session stores only the active user ID in SharedPreferences. The password and other profile values remain in SQLite.
4. `BaseLookBookActivity` loads items and outfits using that ID. Every save writes the same owner ID, so another account's rows do not appear in the current closet.
5. Login looks up the normalized email and compares the submitted password hash. Logout clears the active ID and returns to the welcome screen.

A new installation has an empty wardrobe. Sample image assets and sample seeding have been removed. On upgrade, non-sample personal records are assigned to the first account. The home page shows an add-item prompt when that account has no clothing.

### Add a clothing item

1. Closet opens `AddItemActivity` using an explicit Intent.
2. The source dialog starts the camera or gallery through a registered Activity Result launcher.
3. The camera writes to a private capture file exposed with `FileProvider`. The gallery returns a content URI.
4. `BackgroundRemovalProcessor` asks ML Kit Subject Segmentation for the foreground bitmap.
5. The foreground is written as a temporary PNG. An explicit Intent opens `CaptureReviewActivity` with the private path.
6. The review screen collects name, category, color and brand, copies the final image to app-private storage, creates a `WardrobeItem`, and saves the current collections.

### Generate and save a daily look

`BaseLookBookActivity.randomLook()` chooses either a dress or a top/bottom pair, then adds one available shoe, accessory and bag. `currentDailyLook()` restores item IDs from session preferences, or generates a new selection if none can be restored. `HomeScreen` presents every selected piece without category labels. Up to four pieces use one row; larger looks wrap into three-column rows so five or more are not clipped. Shuffle creates and persists a new selection. The heart toggles an `Outfit` with a stable ID generated from sorted item IDs. Saved daily looks appear in the outfits list and contribute to Favorites.

### Build or edit an outfit

`OutfitBuilderScreen` filters closet items by category and stores selections as IDs in `chosen`. Saving creates or updates an `Outfit` in SQLite. Editing opens the same builder with the outfit ID and selected IDs in Intent extras. `OutfitDetailScreen` resolves every stored ID and displays all pieces in the selected outfit.

### Edit the profile

`ProfileEditScreen` loads current values from the signed-in SQLite account, lets the user update name, age and bio, and saves them to `users`. Email is read-only. A picked avatar is copied to private storage and its path is stored in the account row. The profile screen also reads that user's item, outfit and favorite counts.

## 7. Java source files

All files below are in `app/src/main/java/com/example/lookbook/`.

### Activities and shared UI

- `BaseLookBookActivity.java` - shared Activity base. Initializes style colors, account/wardrobe repositories and the active account; loads only that user's records; guards screens until sign-in; handles sign-up session start and logout; provides explicit Intent routes; restores account-specific daily looks; handles camera, gallery, background removal and avatar selection; builds reusable controls; closes database helpers and ML processor in `onDestroy`.
- `MainActivity.java` - launcher Activity. Displays the welcome page and opens login or sign-up; the Get Started button opens the current session when one exists.
- `LoginActivity.java` - login Activity; delegates its UI to `AccountScreen`, which verifies the email and password against SQLite.
- `SignUpActivity.java` - registration Activity; delegates to `AccountScreen`, which creates a unique local account in SQLite.
- `HomeActivity.java` - Activity shell for `HomeScreen`.
- `ClosetActivity.java` - Activity shell for `ClosetScreen`.
- `AddItemActivity.java` - opens the camera/gallery source dialog.
- `CaptureReviewActivity.java` - reads the cutout image path from its Intent and displays the item review form.
- `ItemDetailActivity.java` - resolves the incoming item ID and opens the item detail renderer.
- `ItemEditActivity.java` - resolves the incoming item ID and opens the item editor.
- `CreateOutfitActivity.java` - reads reset/edit/selection extras and keeps builder draft state while rerendering.
- `OutfitDetailActivity.java` - resolves the item IDs passed for a look and displays its pieces.
- `OutfitsActivity.java` - Activity shell for the saved outfit library.
- `ProfileActivity.java` - Activity shell for the Me page.
- `EditProfileActivity.java` - Activity shell for profile editing.

### Screen renderers

- `AccountScreen.java` - builds login/sign-up forms, checks required fields and email format, requires an 8-character password on signup, provides a show/hide password eye button, calls account creation or password verification, reports duplicate/invalid credentials, starts the user session and navigates between account screens. Password recovery is omitted because this local-only app has no verified recovery service.
- `HomeScreen.java` - builds the daily look card, shuffle action, favorite heart, wardrobe category shortcuts and create-outfit button.
- `ClosetScreen.java` - builds the item search field, category chips, count and item grid; selecting an item opens details.
- `CaptureReviewScreen.java` - displays the cutout and item form, changes category, and saves the image and item record.
- `ItemDetailScreen.java` - displays a selected item and routes to edit or delete.
- `ItemEditScreen.java` - edits a selected item's name, category, color and brand.
- `OutfitBuilderScreen.java` - shows category-filtered closet cards, toggles selected IDs, and saves an outfit name/style.
- `OutfitDetailScreen.java` - builds the selected outfit preview, displaying every resolved item without captions.
- `SavedOutfitsScreen.java` - builds search and style filters, saved outfit cards, and modify/delete actions.
- `ProfileScreen.java` - builds the Me card, avatar, item/outfit/favorite statistics, preferences and log-out action.
- `ProfileEditScreen.java` - builds profile fields, avatar edit action and save/cancel controls.
- `ProfileAvatar.java` - shared circular avatar view. Uses the saved image if present and otherwise shows initials; also provides the edit badge.

### Models, data, and image processing

- `WardrobeItem.java` - data model for one clothing item: stable ID, category, name, local image path, optional placeholder glyph, color and brand.
- `Outfit.java` - data model for a saved combination: stable ID, name, style and an ordered copy of item IDs.
- `LookBookDatabase.java` - `SQLiteOpenHelper` schema owner. Defines database/table names, schema version, foreign keys, indexes, table creation and the place for future upgrade migrations.
- `WardrobeRepository.java` - account-scoped SQLite queries and transactional saves for items/outfits; one-time legacy JSON import excluding sample rows; ownership claim for pre-account records; and daily-favorite counting.
- `UserAccountRepository.java` - creates unique accounts, hashes/verifies passwords, loads and updates each account's profile/settings row, and stores the active user ID in session preferences.
- `BackgroundRemovalProcessor.java` - ML Kit Subject Segmentation wrapper. Takes an image URI, returns a cutout bitmap or an error callback, and releases the segmenter when closed.
- `LookBookStyle.java` - shared color palette, typeface, button/input/card decoration and density conversion helpers.

`ProfileRepository.java` and `UserProfileRepository.java` are removed. `UserAccountRepository.java` now owns both account authentication and profile persistence. The thirteen `assets/sample_clothes/*.png` demo images and their seed code have been removed; the app begins with an empty wardrobe.

### Method-level guide for the central classes

**`BaseLookBookActivity` coordinates the app.** Android calls `onCreate()` for a new Activity instance. The base class initializes colors and repositories, registers camera/gallery result launchers, loads the active account, and calls the concrete Activity's `renderScreen()`. Each concrete Activity supplies `pageLayout()` and `renderScreen()`. `base()` installs the XML root, finds `screenRoot`, and applies system-bar insets. `open()` creates explicit Intents and navigation flags. `onNewIntent()` refreshes state when Android reuses an Activity. `onDestroy()` closes database helpers and the ML Kit processor.

Session methods keep accounts separate: `startSession()` stores the account ID, claims old rows, imports eligible old preferences and loads that account's data; `loadActiveUser()` reloads only rows for the stored ID; `logout()` clears it and clears the back stack; `save()` delegates current in-memory lists to SQLite. Wardrobe methods `randomLook()` and `currentDailyLook()` select/restore only IDs belonging to the current user's items. UI helpers create common text, cards, fields, chips, image tiles, navigation and dp-based layout parameters.

**`UserAccountRepository` and `WardrobeRepository` isolate storage.** The account repository normalizes email, creates accounts, hashes/verifies passwords, reads profile data, and updates profile/avatar/notifications. The wardrobe repository reads account-scoped records, writes that user's items/outfits/relations in one transaction, migrates old JSON once, claims old SQLite rows, and counts favorites. Screen renderers do not write SQL directly.

**`WardrobeItem`, `Outfit`, and `Account` are data models.** They carry values between screen and repository code; they do not draw views or open database connections. `Outfit` keeps an ordered list of item IDs. The database stores metadata and relationships; photo bytes stay in app-private files and only a path is stored in the item/account row.

**An Activity and its `*Screen` renderer have different jobs.** For example, `ClosetActivity` selects `activity_closet.xml`, then delegates to `ClosetScreen.show(this)`. The Activity handles Android lifecycle and navigation; XML supplies a stable root/background; the renderer builds controls and the current number of item cards. This project-specific split supports data-driven screens. Android also supports fully XML-defined screens and Fragments.

**Photo flow:** camera/gallery returns a `Uri`; the base Activity passes it to `BackgroundRemovalProcessor`; ML Kit calls success/failure asynchronously; the review screen collects metadata and saves a PNG in private files; then the repository saves its path and item fields. `FileProvider` gives the camera a restricted URI instead of exposing a raw filesystem path.

### Oral-exam questions to practice

| A professor may ask | A clear answer |
|---|---|
| Why use Activities and Intents? | Each major screen is an Activity. An explicit Intent names the destination class; small stable IDs travel in extras, and the destination reloads records from SQLite. We avoid passing large images through Intents. |
| Why an Activity, renderer and XML layout for a screen? | The Activity owns lifecycle/navigation, the renderer builds dynamic controls, and XML provides the root/background. This is how this project is organized; it is not an Android requirement. |
| Why SQLite? | Accounts, items and outfits are structured related data. Tables, foreign keys, filters and transactions fit these records better than storing all records in one preferences string. |
| Why an `outfit_items` table? | One outfit has many items and an item may be reused in many outfits. This is a many-to-many relation; `position` preserves order. |
| How are users' closets separated? | Every item/outfit has `owner_id`; repository reads filter on it and saves set it to the signed-in account ID. |
| Why hash passwords? | The app creates a random 16-byte salt and derives a 256-bit PBKDF2 hash. Login derives the candidate and uses `MessageDigest.isEqual`; plaintext isn't stored. |
| Is account security production-ready? | No. This is local-only authentication without a server, verified email, recovery, cross-device sync or server-side rate limiting. Hashing is safer than plaintext but does not make it a production auth service. |
| Why also use SharedPreferences? | It holds small session and daily-look state. Relational account/wardrobe/outfit data belongs in SQLite. |
| What do `final`, `abstract`, and `public` mean? | `final` prevents inheritance (or reassignment for a field); `abstract` means a base type needs a concrete subclass; `public` controls visibility outside the package. They answer different questions. `final` does not make an object immutable. |
| How are schema upgrades handled? | `SQLiteOpenHelper` compares the stored DB version with `DATABASE_VERSION` and runs `onUpgrade`. Version 1-to-2 adds accounts/ownership and puts pre-account records under a temporary owner for the first account to claim. |
| How is a daily look generated and favorited? | It chooses a dress or top/bottom combination, then adds each available shoe, accessory and bag from the active user's closet. Selected item IDs are persisted. The home card wraps every selected piece into rows; the heart toggles a saved outfit with a `daily_` ID and the profile counts those separately. |
| Why store image paths instead of image bytes in SQLite? | Photos are larger binary files and are kept in app-private storage. The database stores each file's path and its clothing metadata. Deletion should also clean up the file. |


## 8. XML layouts and Android resources

### Layout files (`app/src/main/res/layout/`)

- `activity_main.xml` - complete welcome layout.
- `activity_login.xml`, `activity_signup.xml` - account screen roots.
- `activity_home.xml`, `activity_closet.xml`, `activity_add_item.xml`, `activity_capture_review.xml` - daily look, closet, add-photo and image-review roots.
- `activity_item_detail.xml`, `activity_item_edit.xml` - item detail/edit roots.
- `activity_create_outfit.xml`, `activity_outfit_detail.xml`, `activity_outfits.xml` - builder, outfit detail and saved outfits roots.
- `activity_profile.xml`, `activity_edit_profile.xml` - profile and profile editor roots.

Each layout belongs to its Activity. The shell resources provide the page root, shared background and content container. Renderer classes then add data-driven controls. Repeated item and outfit cards are built in Java because their count/content changes with the user's closet.

### Drawables, font, and images

- `drawable/bg_button.xml`, `bg_input.xml` - reusable button and input backgrounds.
- `drawable/ic_camera.xml`, `ic_gallery.xml`, `ic_search.xml`, `ic_edit.xml`, `ic_visibility.xml`, `ic_visibility_off.xml` - camera, gallery, search, edit and password visibility vectors.
- `drawable/ic_favorite.xml`, `ic_favorite_outline.xml` - filled/outline heart states.
- `drawable/ic_category_bag.xml`, `ic_category_bottom.xml`, `ic_category_shoe.xml`, `ic_category_top.xml` - closet category vectors.
- `drawable/ic_nav_home.xml`, `ic_nav_closet.xml`, `ic_nav_create.xml`, `ic_nav_outfits.xml`, `ic_nav_me.xml` - bottom navigation vectors.
- `drawable/ic_settings_goal.xml`, `ic_settings_notifications.xml`, `ic_settings_weather.xml` - profile preference vectors.
- `drawable/ic_launcher_background.xml`, `drawable-v24/ic_launcher_foreground.xml`, `mipmap-anydpi-v26/ic_launcher.xml`, `ic_launcher_round.xml`, and density-specific mipmap WebP files - app launcher icon layers and variants.
- `drawable-nodpi/lookbook_background.png` - shared bedroom illustration background.
- `font/jua_regular.ttf` - bundled Jua typeface used in the UI.
- `assets/licenses/Jua-OFL.txt` - license for the bundled Jua font.
- No demo clothing images or preloaded wardrobe records are bundled. Users add their own clothing after creating an account.

### Values and platform configuration

- `values/colors.xml` - named LookBook colors.
- `values/strings.xml` - app label and shared strings.
- `values/themes.xml`, `values-night/themes.xml` - Android theme in day/night resource configurations.
- `xml/file_paths.xml` - limits which private files the camera FileProvider may expose.
- `xml/backup_rules.xml`, `xml/data_extraction_rules.xml` - Android app backup/restore selection.

## 9. Build configuration, dependencies, and tools

- `settings.gradle` - includes the app module and configures plugin/dependency repositories.
- root `build.gradle` - root plugin declaration.
- `app/build.gradle` - Android application plugin, namespace/application ID, SDK levels, Java compatibility, version, and dependencies.
- `gradle/libs.versions.toml` - version catalog for Android Gradle Plugin, AndroidX Activity, AppCompat, Material, ConstraintLayout, JUnit and Espresso.
- `gradle/wrapper/gradle-wrapper.properties` and `gradle/wrapper/gradle-wrapper.jar` - pinned Gradle wrapper distribution.
- `gradlew`, `gradlew.bat` - Unix/Windows wrapper launchers.
- `gradle/gradle-daemon-jvm.properties`, `gradle.properties` - Gradle daemon JDK and Gradle process settings.
- `AndroidManifest.xml` - launcher and private Activity declarations, app theme, ML Kit model metadata and FileProvider.
- `.gitignore` - excludes generated/local project files from Git.
- `app/src/test/.../ExampleUnitTest.java`, `app/src/androidTest/.../ExampleInstrumentedTest.java` - Android Studio starter examples; they are not comprehensive product tests.
- `app/src/main/keepRules/rules.keep` - empty placeholder for optional code-shrinker keep rules.
- `APP_DOCUMENTATION.md`, `APP_DOCUMENTATION.html`, `APP_DOCUMENTATION.pdf` - this source guide and its rendered formats.
- `local.properties` - machine-local Android SDK location; do not commit personal machine paths.

### Libraries and APIs used

| Tool/library | Use |
|---|---|
| Android SDK / Android Studio | Build, package, run and debug the Android application. |
| Java 11 language compatibility | Source and target compatibility configured in Gradle. |
| AndroidX AppCompat | Base Activity and compatibility UI APIs. |
| AndroidX Activity Result API | Lifecycle-aware camera/gallery request and result callbacks. |
| AndroidX Core `FileProvider` | Secure camera access to an app-private capture file. |
| Android Material Components | Theme and UI library dependency. |
| Android `SQLiteOpenHelper` / SQLite | Local relational persistence for accounts, profiles, closet items, outfits and ownership links. |
| Android `SharedPreferences` | Active user ID, one-time legacy migration marker and per-account daily-look selection IDs. |
| Google ML Kit Subject Segmentation | On-device clothing foreground cutout processing. |
| Android platform Views / XML resources | Screen controls, layouts, drawables and app configuration. |
| JUnit / AndroidX Test / Espresso | Test dependencies from the starter Android project; no comprehensive app suite is present. |

No ORM (such as Room), remote database, analytics SDK, external icon package, or account service is configured.

## 10. Data safety, lifecycle, and maintenance notes

- Database reads use `Cursor` objects with try-with-resources so cursors close after use.
- A write is atomic because all related row changes run in a transaction.
- Foreign-key cascades prevent an outfit relation from pointing at a removed item/outfit.
- Photos are stored as files; deleting an item row does not currently remove its image file. A future cleanup may delete an image when no record refers to it.
- The one-time legacy import is guarded by a preference flag. If changing the migration, keep it repeatable-safe and do not mark it complete before the transaction succeeds.
- When the schema changes, increment `DATABASE_VERSION` and add a data-preserving `onUpgrade` path. Avoid dropping tables containing user data.
- Activities reload records when reused with `onNewIntent`; the base Activity closes the SQLite helper and ML Kit processor during destruction.
- `SharedPreferences` values are local to this app installation. Clearing app data removes them and the SQLite database/files.

## 11. Tests and exception-handling status

### Tests present in the repository

Gradle includes JUnit, AndroidX Test and Espresso dependencies, but the checked-in test classes are Android Studio starter examples:

- `ExampleUnitTest` only asserts that `2 + 2` equals `4`; it does not call LookBook code.
- `ExampleInstrumentedTest` only checks that the app package is `com.example.lookbook`; it does not test a screen, account, database or photo flow.

So **the app's tests are not complete**. There is no meaningful automated coverage for registration/login, account isolation, schema migration, item/outfit persistence, favorites, editing, image handling or UI navigation. Test libraries are tools, not evidence that tests exist. Useful next tests would cover duplicate email and wrong password; that stored passwords are not plaintext; two-user ownership isolation; outfit item order and transaction rollback; favorite counting; malformed/legacy import; and Espresso flows for signup, adding an item, creating an outfit, favoriting and logout. Device/emulator tests are needed for Android APIs and ML Kit.

### Existing error handling

- `AccountScreen` validates missing fields, email syntax, signup password length, duplicate email and incorrect credentials, then shows a Toast.
- SQLite's unique email constraint is caught as `SQLiteConstraintException` in `UserAccountRepository.createAccount()` and returned as a duplicate-account result.
- Password provider errors (`GeneralSecurityException`) become `IllegalStateException`. The account screen does not catch unexpected database/crypto exceptions.
- Database cursors use try-with-resources so they close automatically. `WardrobeRepository.save()` and `claimLegacyRows()` always call `endTransaction()` in `finally`; they call `setTransactionSuccessful()` only after all statements succeed, so SQLite rolls back a failed write.
- Camera launch, avatar file copy, cutout preparation and capture-review save catch file/image errors and show a generic message. `BackgroundRemovalProcessor` forwards asynchronous ML Kit failure to its failure listener and catches synchronous image/URI setup errors.
- Old JSON migration catches malformed input so it does not stop startup. The catch is broad and silent, so a bad record can cause the rest of that old JSON array to be skipped without a visible warning.

**Exception handling is partial, not complete.** Some file API return values are ignored (`mkdirs()`, `Bitmap.compress()`, `File.delete()`); a failure may leave a partial/orphan image or may not be reported. Broad `catch (Exception)` can hide the real cause. Most SQLite read/write exceptions are not translated into user-facing recovery messages. Some image decode paths can return `null` and render a blank image. There is no app-wide crash reporting/logging strategy. Improvements would catch expected error types close to their source, check every file/bitmap result, safely log technical causes, and show a recovery action without exposing sensitive data.

This is a source inspection, not a claim that tests were executed in this turn. The earlier Java compilation did not prove runtime behavior or test coverage.

## 12. Build and verification

Open the project root in Android Studio, sync Gradle, select a device/emulator, and run the `app` configuration. `Build > Make Project` compiles the current sources and resources. Install the compile SDK requested by Gradle if Android Studio prompts for it. The app's minimum SDK is 24 and target SDK is 37.

Prior work compiled all 34 Java files against cached Android/AndroidX dependencies. A full `gradlew assembleDebug` could not be verified: the configured Java 25 toolchain download was unavailable, and the Java 17 retry could not connect to Gradle's local daemon. Build packaging and runtime behavior still need verification in Android Studio and on a working device/emulator.
