package com.example.lookbook;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Creates and upgrades LookBook's local relational database. */
final class LookBookDatabase extends SQLiteOpenHelper {
    static final String DATABASE_NAME = "lookbook.db";
    private static final int DATABASE_VERSION = 2;
    static final long LEGACY_USER_ID = 0L;

    static final String USERS = "users";
    static final String ITEMS = "items";
    static final String OUTFITS = "outfits";
    static final String OUTFIT_ITEMS = "outfit_items";

    LookBookDatabase(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase database) {
        super.onConfigure(database);
        database.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        createUsersTable(database);
        createItemsTable(database);
        createOutfitsTable(database);
        createOutfitItemsTable(database);
        createIndexes(database);
    }

    private void createUsersTable(SQLiteDatabase database) {
        database.execSQL("CREATE TABLE " + USERS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "age TEXT NOT NULL DEFAULT '', "
                + "email TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                + "password_hash TEXT NOT NULL, "
                + "bio TEXT NOT NULL DEFAULT 'Add a little about your style', "
                + "avatar_path TEXT, "
                + "notifications_enabled INTEGER NOT NULL DEFAULT 1)");
    }

    private void createItemsTable(SQLiteDatabase database) {
        database.execSQL("CREATE TABLE " + ITEMS + " ("
                + "id TEXT PRIMARY KEY, "
                + "owner_id INTEGER NOT NULL, "
                + "category TEXT NOT NULL, "
                + "name TEXT NOT NULL, "
                + "image_path TEXT, "
                + "placeholder_icon TEXT, "
                + "color TEXT NOT NULL DEFAULT '', "
                + "brand TEXT NOT NULL DEFAULT '', "
                + "FOREIGN KEY (owner_id) REFERENCES " + USERS + "(id) ON DELETE CASCADE)");
    }

    private void createOutfitsTable(SQLiteDatabase database) {
        database.execSQL("CREATE TABLE " + OUTFITS + " ("
                + "id TEXT PRIMARY KEY, "
                + "owner_id INTEGER NOT NULL, "
                + "name TEXT NOT NULL, "
                + "style TEXT NOT NULL DEFAULT 'Casual', "
                + "FOREIGN KEY (owner_id) REFERENCES " + USERS + "(id) ON DELETE CASCADE)");
    }

    private void createOutfitItemsTable(SQLiteDatabase database) {
        database.execSQL("CREATE TABLE " + OUTFIT_ITEMS + " ("
                + "outfit_id TEXT NOT NULL, "
                + "item_id TEXT NOT NULL, "
                + "position INTEGER NOT NULL, "
                + "PRIMARY KEY (outfit_id, item_id), "
                + "FOREIGN KEY (outfit_id) REFERENCES " + OUTFITS + "(id) ON DELETE CASCADE, "
                + "FOREIGN KEY (item_id) REFERENCES " + ITEMS + "(id) ON DELETE CASCADE)");
    }

    private void createIndexes(SQLiteDatabase database) {
        database.execSQL("CREATE INDEX IF NOT EXISTS index_items_owner_category ON " + ITEMS + "(owner_id, category)");
        database.execSQL("CREATE INDEX IF NOT EXISTS index_outfits_owner ON " + OUTFITS + "(owner_id)");
        database.execSQL("CREATE INDEX IF NOT EXISTS index_outfit_items_item ON " + OUTFIT_ITEMS + "(item_id)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            migrateToVersionTwo(database);
        }
    }

    private void migrateToVersionTwo(SQLiteDatabase database) {
        createUsersTable(database);

        ContentValues legacyUser = new ContentValues();
        legacyUser.put("id", LEGACY_USER_ID);
        legacyUser.put("name", "Previous local profile");
        legacyUser.put("email", "legacy@lookbook.invalid");
        legacyUser.put("password_hash", "");
        database.insertOrThrow(USERS, null, legacyUser);

        database.execSQL("ALTER TABLE " + ITEMS + " ADD COLUMN owner_id INTEGER "
                + "REFERENCES " + USERS + "(id) ON DELETE CASCADE");
        database.execSQL("ALTER TABLE " + OUTFITS + " ADD COLUMN owner_id INTEGER "
                + "REFERENCES " + USERS + "(id) ON DELETE CASCADE");
        database.execSQL("UPDATE " + ITEMS + " SET owner_id = " + LEGACY_USER_ID + " WHERE owner_id IS NULL");
        database.execSQL("UPDATE " + OUTFITS + " SET owner_id = " + LEGACY_USER_ID + " WHERE owner_id IS NULL");

        // Keep user-created records; remove the bundled demo rows during upgrade.
        database.execSQL("DELETE FROM " + OUTFITS + " WHERE id LIKE '%sample_%'");
        database.execSQL("DELETE FROM " + ITEMS + " WHERE id LIKE 'sample_%'");

        database.execSQL("CREATE INDEX IF NOT EXISTS index_items_owner_category ON " + ITEMS + "(owner_id, category)");
        database.execSQL("CREATE INDEX IF NOT EXISTS index_outfits_owner ON " + OUTFITS + "(owner_id)");
        database.execSQL("CREATE INDEX IF NOT EXISTS index_outfit_items_item ON " + OUTFIT_ITEMS + "(item_id)");
    }
}
