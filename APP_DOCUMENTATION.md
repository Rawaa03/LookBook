# LookBook Android App - Complete Code Guide

This guide documents the current project at C:\Users\HUAWEI\AndroidStudioProjects\LookBook. It explains how the app is organized, how screens navigate with Intents, how data is stored, and what each Java and resource file is for.

## 1. App overview

LookBook is a native Android fashion closet prototype. Users browse sample clothing, add a closet piece with the camera or gallery, remove photo backgrounds on-device, edit clothing details, assemble outfits from categories, save generated looks, and edit a local profile.

The design uses the supplied bedroom photograph as a shared backdrop, rose and cream cards, dark text on cards, light text over the photo, custom vector icons, and the Jua font. Try-on is intentionally not included.

Each major interface is an Android Activity with a matching XML layout in res/layout. BaseLookBookActivity handles shared setup and navigation. Existing *Screen.java renderers fill the screenRoot XML container with controls and repeated data-driven cards. The welcome screen is fully declared in activity_main.xml.

## 2. Project structure and screen map

Main Java source package: app/src/main/java/com/example/lookbook/ (package com.example.lookbook).

| Activity class | Layout XML | Purpose |
|---|---|---|
| MainActivity | activity_main.xml | Welcome/launcher |
| LoginActivity | activity_login.xml | Login |
| SignUpActivity | activity_signup.xml | Account creation |
| HomeActivity | activity_home.xml | Daily generated look and category shortcuts |
| ClosetActivity | activity_closet.xml | Search, category filters, clothing grid |
| AddItemActivity | activity_add_item.xml | Camera/gallery source dialog |
| CaptureReviewActivity | activity_capture_review.xml | Cutout preview and item form |
| ItemDetailActivity | activity_item_detail.xml | Item preview, modify, delete |
| ItemEditActivity | activity_item_edit.xml | Edit item details |
| CreateOutfitActivity | activity_create_outfit.xml | Select pieces and save an outfit |
| OutfitDetailActivity | activity_outfit_detail.xml | Show all outfit pieces |
| OutfitsActivity | activity_outfits.xml | Saved outfit library |
| ProfileActivity | activity_profile.xml | Profile and preferences |
| EditProfileActivity | activity_edit_profile.xml | Edit local profile |

Each activity_*.xml screen layout (except activity_main.xml) declares a FrameLayout pageRoot, the shared background ImageView, and the vertical screenRoot container. The renderer adds the view hierarchy to that container. This keeps the existing appearance and puts each screen's root structure in its own XML.

Models, repositories, image processors, and reusable view helpers are plain Java classes and do not need an Activity or screen layout. The white-window overlay on a blue circle in Android Studio is the IDE's Activity icon, not an app view.

## 3. Intents and navigation

### Explicit Intents

An explicit Intent names an Activity class in this application. BaseLookBookActivity routes between screens with startActivity. For example, tapping a closet item creates an Intent targeting ItemDetailActivity and puts the item ID in an extra named lookbook.item_id. ItemDetailActivity reads that extra, looks up the matching WardrobeItem, and renders the detail view.

The same pattern opens login, sign-up, home, closet, outfit builder, saved outfits, profile, item edit, and outfit detail. Outfit detail receives a list of item IDs. The builder receives an outfit ID when editing, selected IDs when continuing a draft, and a reset flag when starting fresh. IDs are passed instead of bitmaps or whole objects so Intent payloads stay small.

Bottom-tab destinations use FLAG_ACTIVITY_CLEAR_TOP and FLAG_ACTIVITY_SINGLE_TOP. This reuses a destination already in the task where possible. BaseLookBookActivity.onNewIntent reloads saved closet/outfit records and redraws the destination. Detail/edit navigation uses normal Activity back-stack behavior.

### Camera and gallery handoffs

Camera/gallery are external Android components, so the app delegates to them through ActivityResultContracts.TakePicture and GetContent. Those modern AndroidX launchers wrap the Intent handoff and deliver typed results. The camera receives a FileProvider URI under app-private storage. The gallery returns a content URI. Both result paths call the same background-removal method.

### Lifecycle

BaseLookBookActivity.onCreate initializes theme colors, repositories, sample data and image-result launchers, then calls the subclass's renderScreen method. The specific Activity chooses an XML resource and screen renderer. onNewIntent refreshes reused tab screens. onDestroy closes the ML Kit segmenter.

## 4. Java files: shared Activity and screen Activities

- BaseLookBookActivity.java: shared superclass for every app Activity. It loads closet/outfit/profile state, seeds sample data once, registers camera/gallery launchers, applies system-bar insets, and dispatches renderScreen. It contains Intent routes/extras; methods to save daily looks; photo capture, gallery, background-removal, and profile-photo flows; plus common layout/style helpers. Helpers include base, body, top, nav, row, col, card, text, field, button, chip, shape, stroke, p, and d. Item helpers include itemCell, piece, tile, and decodeItemBitmap.
- MainActivity.java: welcome/launcher Activity. Overrides pageLayout and renderScreen to display the welcome XML.
- HomeActivity.java: uses activity_home.xml and renders HomeScreen.
- ClosetActivity.java: uses activity_closet.xml and renders ClosetScreen.
- AddItemActivity.java: uses its own page shell and opens the add-photo-source dialog.
- CaptureReviewActivity.java: receives the PNG path in an Intent extra, loads the cutout, and renders the item review UI.
- ItemDetailActivity.java: receives an item ID, resolves the WardrobeItem, and renders ItemDetailScreen.
- ItemEditActivity.java: resolves the incoming item ID and renders ItemEditScreen.
- CreateOutfitActivity.java: reads reset, outfit ID, and selected item IDs from extras. draftLoaded prevents selection rerenders from clearing the in-progress builder. onNewIntent resets that flag when a new builder request arrives.
- OutfitDetailActivity.java: resolves item IDs from extras and displays the outfit.
- OutfitsActivity.java: renders the saved-outfit library.
- ProfileActivity.java: renders the Me page.
- EditProfileActivity.java: renders the profile editor.
- LoginActivity.java and SignUpActivity.java: use AccountScreen in login and sign-up mode.

The Activity classes are intentionally small. Shared setup lives in BaseLookBookActivity; each Activity chooses its XML and delegates detailed UI construction to its renderer.

## 5. Java files: screen renderers

- AccountScreen.java: creates login/sign-up input cards, validates required fields, saves demo registration identity, switches account Activities, and displays the forgot-password placeholder.
- HomeScreen.java: daily outfit card, shuffle, heart, category tiles, and home navigation. The heart toggles between solid and outline vectors. Clothing previews omit labels.
- ClosetScreen.java: closet header, add control, search field, filter chips, item count/grid. matches applies text search; tapping a piece opens item details.
- CaptureReviewScreen.java: shows the background-removed bitmap and collects name/category/color/brand. Category chips update pendingCat; save stores a transparent PNG and WardrobeItem.
- ItemDetailScreen.java: item image/metadata plus modify and confirmed delete actions.
- ItemEditScreen.java: edits name/category/color/brand and persists updates.
- OutfitBuilderScreen.java: category chips, available closet grid, selected preview, outfit name/style and save. chosen stores IDs while the screen redraws.
- OutfitDetailScreen.java: shows each piece horizontally without captions, with a route to start another outfit.
- SavedOutfitsScreen.java: search/style filters and outfit cards with modify/delete controls. itemsFor maps stored IDs back to closet items.
- ProfileScreen.java: Me card, avatar, statistics and preference rows. stat/addIcon/addSetting build reusable rows/cards.
- ProfileEditScreen.java: name, age and editable bio; email is read-only, and no password input is provided.

## 6. Data, models, and processing Java files

- WardrobeItem.java: a closet item: stable ID, category, name, color, brand, local image path and optional placeholder glyph.
- Outfit.java: saved look: ID, name, style and copied list of item IDs.
- WardrobeRepository.java: JSON serialization/deserialization in SharedPreferences. Loads items/outfits, saves both collections, copies 13 bundled sample images into app-private storage once, and seeds four demo outfits once.
- ProfileRepository.java: separate SharedPreferences file storing name, age, email, bio, avatar path and notification setting.
- ProfileAvatar.java: reusable circular avatar using a saved photo or initials fallback, with edit badge.
- LookBookStyle.java: shared palette, Jua text/buttons, rounded/outlined surfaces, and dp conversion.
- BackgroundRemovalProcessor.java: ML Kit Subject Segmentation wrapper. process creates InputImage from a URI, returns the foreground bitmap or failure callback; close releases the segmenter.

## 7. Main user flows

### Add clothing

Closet starts AddItemActivity with an explicit Intent. The user chooses camera or gallery. The camera writes to a FileProvider URI; gallery supplies an image URI. BaseLookBookActivity passes either URI to BackgroundRemovalProcessor. The result is saved temporarily as PNG and CaptureReviewActivity receives its path in an explicit Intent. The review form accepts name, category, color and brand. Save stores the final transparent PNG in app-private storage, creates a WardrobeItem, and persists the collection.

### Build and save an outfit

randomLook selects a dress or top/bottom pair, then shoes and optionally a bag. currentDailyLook loads the last selection from local session preferences or generates one. shuffleDailyLook generates and persists another. The heart gives a combination a stable ID from sorted item IDs; toggling it adds/removes an Outfit record, which appears on the Outfits screen.

In CreateOutfitActivity, category chips filter the available closet pieces. Selection toggles item IDs in chosen. Save stores selected IDs, title and style. Editing starts the same Activity with the saved outfit ID and preselects its closet pieces.

### Profile

ProfileRepository stores local name/age/email/bio/avatar. The profile-photo picker copies the chosen image into app-private storage. Name, age and bio can be edited; email is read-only. There is no backend authentication or password reset service, so those parts are prototype UI.

## 8. XML and resource files

### Layouts

- activity_main.xml: welcome background, logo, Get Started, login and signup controls.
- activity_home.xml, activity_closet.xml, activity_add_item.xml, activity_capture_review.xml, activity_item_detail.xml, activity_item_edit.xml, activity_create_outfit.xml, activity_outfit_detail.xml, activity_outfits.xml, activity_profile.xml, activity_edit_profile.xml, activity_login.xml, activity_signup.xml: per-Activity XML shell with pageRoot, the common bedroom background, and screenRoot for renderer-created controls.

### Drawables and values

- drawable-nodpi/lookbook_background.png: common bedroom background.
- bg_button.xml, bg_input.xml: rounded button and input surfaces.
- ic_favorite.xml and ic_favorite_outline.xml: active and inactive heart.
- ic_camera.xml, ic_gallery.xml, ic_search.xml, ic_edit.xml: photo/search/edit actions.
- ic_category_top.xml, ic_category_bottom.xml, ic_category_shoe.xml, ic_category_bag.xml: category symbols.
- ic_nav_home.xml, ic_nav_closet.xml, ic_nav_create.xml, ic_nav_outfits.xml, ic_nav_me.xml: navigation.
- ic_settings_goal.xml, ic_settings_notifications.xml, ic_settings_weather.xml: preference icons.
- ic_launcher_background.xml, drawable-v24/ic_launcher_foreground.xml, mipmap density icon files: app launcher graphics.
- values/colors.xml: LookBook palette including lb_ink, lb_muted, lb_rose, lb_pink, lb_paper and lb_line.
- values/strings.xml: app label and common copy; some renderer text remains inline.
- values/themes.xml and values-night/themes.xml: Material 3 DayNight no-action-bar theme and system bar appearance.
- xml/file_paths.xml: restricts FileProvider URI sharing to the camera capture location.
- xml/backup_rules.xml and xml/data_extraction_rules.xml: Android backup behavior.
- font/jua_regular.ttf and assets/licenses/Jua-OFL.txt: bundled typeface and license.
- assets/sample_clothes/*.png: thirteen transparent samples (coat, tops, bottoms, dress, shoes, bags).
- keepRules/rules.keep: reserved code-shrinker rules file.

## 9. Build files, dependencies, and tools

- AndroidManifest.xml: declares launcher and private Activities, FileProvider, and ML Kit segmentation model metadata. Only MainActivity is exported and contains MAIN/LAUNCHER.
- app/build.gradle: namespace/app ID, SDK versions, Java 11 compatibility, app version, and dependencies.
- root build.gradle: Android plugin declaration.
- settings.gradle: repositories and app module inclusion.
- gradle/libs.versions.toml: version catalog for AGP, AndroidX Activity/AppCompat, Material, ConstraintLayout, JUnit and Espresso.
- gradle/wrapper/gradle-wrapper.properties and gradle-wrapper.jar, gradlew and gradlew.bat: pinned Gradle distribution and launchers.
- gradle/gradle-daemon-jvm.properties: selected daemon JDK. gradle.properties: JVM memory/encoding/configuration cache.
- local.properties: machine-local Android SDK path; normally not shared.
- .gitignore: ignores local/generated files. .idea, .gradle and build folders are generated IDE/build state.
- app/src/test/.../ExampleUnitTest.java and app/src/androidTest/.../ExampleInstrumentedTest.java: Android Studio starter examples, not comprehensive app tests.

Tools/libraries: Android Studio; Android SDK Build Tools; Java 11 source/target compatibility; AndroidX AppCompat and Activity Result API; Material 3 theme and Android platform Views; Google ML Kit Subject Segmentation dependency (play-services-mlkit-subject-segmentation 16.0.0-beta1); SharedPreferences and org.json; FileProvider; custom vector XML; bundled Jua font. No server/backend/database service, icon pack, online authentication, or try-on library is connected.

## 10. Build and verification

Open C:\Users\HUAWEI\AndroidStudioProjects\LookBook in Android Studio, sync Gradle, select a device and run the app configuration. Build > Make Project compiles changed app code/resources; Build > Rebuild Project makes a fresh build. Install Android API 37 if Studio requests it. Minimum supported API is 24.

For this update, the Java syntax parser passed and Android aapt2 compiled the resource XML. A full Gradle assembleDebug could not run in this execution sandbox because Gradle failed to connect to its local daemon over loopback. Therefore an APK build is not claimed as verified here. Use Make Project in Android Studio to confirm integration on the local project.

## 11. Course concepts

- Activity: a UI component declared in the manifest. LookBook uses separate Activities for its principal screens.
- XML layout: the Activity's visual root resource loaded through R.layout and setContentView.
- Explicit Intent: specifies the destination Activity class, as used for app navigation.
- Extras: key/value data sent with the Intent, usually IDs so the destination can load persisted data.
- Implicit/system handoff: camera/gallery request handled by Android's installed component.
- Manifest: declares the Activities, launcher, provider, and dependencies.
- Activity Result API: receives the external Activity result in a lifecycle-aware callback.
- R class: generated resource identifiers for layouts, views, drawables, colors, fonts and strings.
- Activity lifecycle: onCreate initializes, onNewIntent refreshes a reused page, onDestroy releases ML resources.
