package com.example.lookbook;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/** Reads and writes the signed-in user's closet and outfits in SQLite. */
public final class WardrobeRepository implements AutoCloseable {
    private static final String LEGACY_PREFERENCES = "lookbook";
    private static final String KEY_MIGRATED = "sqlite_migration_complete";

    private final LookBookDatabase databaseHelper;
    private final SharedPreferences legacyPreferences;
    private final Context context;

    public WardrobeRepository(Context context) {
        Context appContext = context.getApplicationContext();
        this.context = appContext;
        databaseHelper = new LookBookDatabase(appContext);
        legacyPreferences = appContext.getSharedPreferences(LEGACY_PREFERENCES, Context.MODE_PRIVATE);
    }

    public ArrayList<WardrobeItem> loadItems(long userId) {
        ArrayList<WardrobeItem> items = new ArrayList<>();
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        try (Cursor cursor = database.query(LookBookDatabase.ITEMS,
                new String[]{"id", "category", "name", "image_path", "placeholder_icon", "color", "brand"},
                "owner_id = ?", new String[]{String.valueOf(userId)}, null, null,
                "name COLLATE NOCASE ASC")) {
            while (cursor.moveToNext()) {
                items.add(new WardrobeItem(cursor.getString(0), cursor.getString(1), cursor.getString(2),
                        cursor.getString(3), cursor.getString(4), cursor.getString(5), cursor.getString(6)));
            }
        }
        return items;
    }

    public ArrayList<Outfit> loadOutfits(long userId) {
        ArrayList<Outfit> outfits = new ArrayList<>();
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        try (Cursor cursor = database.query(LookBookDatabase.OUTFITS,
                new String[]{"id", "name", "style"}, "owner_id = ?",
                new String[]{String.valueOf(userId)}, null, null, "name COLLATE NOCASE ASC")) {
            while (cursor.moveToNext()) {
                String outfitId = cursor.getString(0);
                ArrayList<String> itemIds = new ArrayList<>();
                try (Cursor items = database.query(LookBookDatabase.OUTFIT_ITEMS,
                        new String[]{"item_id"}, "outfit_id = ?", new String[]{outfitId},
                        null, null, "position ASC")) {
                    while (items.moveToNext()) itemIds.add(items.getString(0));
                }
                outfits.add(new Outfit(outfitId, cursor.getString(1), cursor.getString(2), itemIds));
            }
        }
        return outfits;
    }

    /** Replaces one user's records and relationships as a single atomic transaction. */
    public void save(long userId, ArrayList<WardrobeItem> items, ArrayList<Outfit> outfits) {
        SQLiteDatabase database = databaseHelper.getWritableDatabase();
        Set<String> itemIds = new HashSet<>();
        for (WardrobeItem item : items) itemIds.add(item.id);

        database.beginTransaction();
        try {
            String owner = String.valueOf(userId);
            database.delete(LookBookDatabase.OUTFIT_ITEMS,
                    "outfit_id IN (SELECT id FROM outfits WHERE owner_id = ?)", new String[]{owner});
            database.delete(LookBookDatabase.OUTFITS, "owner_id = ?", new String[]{owner});
            database.delete(LookBookDatabase.ITEMS, "owner_id = ?", new String[]{owner});

            for (WardrobeItem item : items) {
                ContentValues values = new ContentValues();
                values.put("id", item.id);
                values.put("owner_id", userId);
                values.put("category", item.category);
                values.put("name", item.name);
                values.put("image_path", item.imagePath);
                values.put("placeholder_icon", item.placeholderIcon);
                values.put("color", item.color);
                values.put("brand", item.brand);
                database.insertOrThrow(LookBookDatabase.ITEMS, null, values);
            }

            for (Outfit outfit : outfits) {
                ContentValues values = new ContentValues();
                values.put("id", outfit.id);
                values.put("owner_id", userId);
                values.put("name", outfit.name);
                values.put("style", outfit.style);
                database.insertOrThrow(LookBookDatabase.OUTFITS, null, values);

                for (int position = 0; position < outfit.itemIds.size(); position++) {
                    String itemId = outfit.itemIds.get(position);
                    if (!itemIds.contains(itemId)) continue;
                    ContentValues relation = new ContentValues();
                    relation.put("outfit_id", outfit.id);
                    relation.put("item_id", itemId);
                    relation.put("position", position);
                    database.insertOrThrow(LookBookDatabase.OUTFIT_ITEMS, null, relation);
                }
            }
            database.setTransactionSuccessful();
        } finally {
            database.endTransaction();
        }
    }

    /** Assigns pre-account local rows to the first account created after upgrading. */
    public void claimLegacyRows(long userId) {
        SQLiteDatabase database = databaseHelper.getWritableDatabase();
        database.beginTransaction();
        try {
            ContentValues owner = new ContentValues();
            owner.put("owner_id", userId);
            String legacyId = String.valueOf(LookBookDatabase.LEGACY_USER_ID);
            database.update(LookBookDatabase.ITEMS, owner, "owner_id = ?", new String[]{legacyId});
            database.update(LookBookDatabase.OUTFITS, owner, "owner_id = ?", new String[]{legacyId});
            database.delete(LookBookDatabase.USERS, "id = ?", new String[]{legacyId});
            database.setTransactionSuccessful();
        } finally {
            database.endTransaction();
        }
    }

    /** Removes obsolete copies of the bundled sample images left by earlier builds. */
    public void removeLegacySampleFiles() {
        File directory = new File(context.getFilesDir(), "sample_clothes");
        File[] oldFiles = directory.listFiles();
        if (oldFiles == null) return;
        for (File file : oldFiles) {
            if (file.isFile()) file.delete();
        }
        directory.delete();
    }

    /** Imports old JSON records once, excluding the removed bundled sample wardrobe. */
    public void migrateLegacyPreferences(long userId) {
        if (legacyPreferences.getBoolean(KEY_MIGRATED, false)) return;

        ArrayList<WardrobeItem> items = loadItems(userId);
        ArrayList<Outfit> outfits = loadOutfits(userId);
        mergeUniqueItems(items, readLegacyItems());
        mergeLegacyOutfits(outfits, readLegacyOutfits());
        if (!items.isEmpty() || !outfits.isEmpty()) save(userId, items, outfits);
        legacyPreferences.edit().putBoolean(KEY_MIGRATED, true).apply();
    }

    public int countFavorites(ArrayList<Outfit> outfits) {
        int count = 0;
        for (Outfit outfit : outfits) if (isFavorite(outfit)) count++;
        return count;
    }

    public static boolean isFavorite(Outfit outfit) {
        return outfit.id.startsWith("daily_");
    }

    private ArrayList<WardrobeItem> readLegacyItems() {
        ArrayList<WardrobeItem> items = new ArrayList<>();
        try {
            JSONArray rows = new JSONArray(legacyPreferences.getString("items", "[]"));
            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.getJSONObject(i);
                String id = row.getString("id");
                if (id.startsWith("sample_")) continue;
                items.add(new WardrobeItem(id, row.getString("cat"), row.getString("name"),
                        row.optString("path", null), null, row.optString("color", ""), row.optString("brand", "")));
            }
        } catch (Exception ignored) {
            // Ignore malformed legacy JSON and keep any valid rows already imported.
        }
        return items;
    }

    private ArrayList<Outfit> readLegacyOutfits() {
        ArrayList<Outfit> outfits = new ArrayList<>();
        try {
            JSONArray rows = new JSONArray(legacyPreferences.getString("outfits", "[]"));
            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.getJSONObject(i);
                String id = row.getString("id");
                if (id.contains("sample_")) continue;
                ArrayList<String> ids = new ArrayList<>();
                JSONArray values = row.getJSONArray("ids");
                boolean containsSampleItem = false;
                for (int j = 0; j < values.length(); j++) {
                    String itemId = values.getString(j);
                    if (itemId.startsWith("sample_")) containsSampleItem = true;
                    ids.add(itemId);
                }
                if (!containsSampleItem) {
                    outfits.add(new Outfit(id, row.getString("name"), row.optString("style", "Casual"), ids));
                }
            }
        } catch (Exception ignored) {
            // Ignore malformed legacy JSON and keep any valid rows already imported.
        }
        return outfits;
    }

    private void mergeUniqueItems(ArrayList<WardrobeItem> destination, ArrayList<WardrobeItem> additions) {
        Set<String> knownIds = new HashSet<>();
        for (WardrobeItem item : destination) knownIds.add(item.id);
        for (WardrobeItem item : additions) if (knownIds.add(item.id)) destination.add(item);
    }

    private void mergeLegacyOutfits(ArrayList<Outfit> destination, ArrayList<Outfit> additions) {
        Set<String> knownIds = new HashSet<>();
        for (Outfit outfit : destination) knownIds.add(outfit.id);
        for (Outfit outfit : additions) if (knownIds.add(outfit.id)) destination.add(outfit);
    }

    @Override
    public void close() {
        databaseHelper.close();
    }
}
