package com.example.lookbook;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;

/** Owns local persistence so screen code does not serialize app data. */
public final class WardrobeRepository {
    private static final String PREFS = "lookbook";
    private final SharedPreferences preferences;
    private final Context context;

    public WardrobeRepository(Context context) {
        this.context = context.getApplicationContext();
        preferences = this.context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Adds the supplied sample wardrobe once, preserving any items the user already saved. */
    public boolean seedSampleItems(ArrayList<WardrobeItem> items) {
        if (preferences.getBoolean("sample_clothes_seeded", false)) return false;
        String[][] samples = {
                {"sample_coat", "Tops", "Burgundy coat", "coat_burgundy.png"},
                {"sample_blouse", "Tops", "Blue striped blouse", "top_striped.png"},
                {"sample_pink_top", "Tops", "Pink draped top", "top_pink.png"},
                {"sample_camel_top", "Tops", "Camel sleeveless top", "top_camel.png"},
                {"sample_jeans_light", "Bottoms", "Light wash jeans", "jeans_light.png"},
                {"sample_sweats", "Bottoms", "Gray lounge pants", "sweatpants_gray.png"},
                {"sample_jeans_dark", "Bottoms", "Dark wide-leg jeans", "jeans_dark.png"},
                {"sample_dress", "Dresses", "Black and ivory dress", "dress_colorblock.png"},
                {"sample_sneakers", "Shoes", "White striped sneakers", "sneakers.png"},
                {"sample_sandals", "Shoes", "Brown sandals", "sandals_brown.png"},
                {"sample_bag_black", "Bags", "Black top-handle bag", "bag_black.png"},
                {"sample_bag_brown", "Bags", "Brown mini bag", "bag_brown.png"},
                {"sample_bag_beige", "Bags", "Beige handbag", "bag_beige.png"}
        };
        File folder = new File(context.getFilesDir(), "sample_clothes");
        if (!folder.exists() && !folder.mkdirs()) return false;
        for (String[] sample : samples) {
            File image = new File(folder, sample[3]);
            try {
                if (!image.exists()) {
                    try (InputStream input = context.getAssets().open("sample_clothes/" + sample[3]);
                         FileOutputStream output = new FileOutputStream(image)) {
                        byte[] buffer = new byte[8192];
                        int count;
                        while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
                    }
                }
                items.add(new WardrobeItem(sample[0], sample[1], sample[2], image.getAbsolutePath(), null));
            } catch (Exception ignored) { }
        }
        preferences.edit().putBoolean("sample_clothes_seeded", true).apply();
        return true;
    }

    public ArrayList<WardrobeItem> loadItems() {
        ArrayList<WardrobeItem> result = new ArrayList<>();
        try {
            JSONArray rows = new JSONArray(preferences.getString("items", "[]"));
            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.getJSONObject(i);
                result.add(new WardrobeItem(row.getString("id"), row.getString("cat"), row.getString("name"), row.optString("path", null), null, row.optString("color", ""), row.optString("brand", "")));
            }
        } catch (Exception ignored) { }
        return result;
    }

    public ArrayList<Outfit> loadOutfits() {
        ArrayList<Outfit> result = new ArrayList<>();
        try {
            JSONArray rows = new JSONArray(preferences.getString("outfits", "[]"));
            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.getJSONObject(i);
                ArrayList<String> ids = new ArrayList<>();
                JSONArray values = row.getJSONArray("ids");
                for (int j = 0; j < values.length(); j++) ids.add(values.getString(j));
                result.add(new Outfit(row.getString("id"), row.getString("name"), row.optString("style", "Casual"), ids));
            }
        } catch (Exception ignored) { }
        return result;
    }

    /** Adds example outfit cards once so the Outfits page is populated on first use. */
    public boolean seedSampleOutfits(ArrayList<Outfit> outfits) {
        if (preferences.getBoolean("sample_outfits_seeded", false)) return false;
        outfits.add(new Outfit("sample_outfit_casual", "City stroll", "Casual", java.util.Arrays.asList("sample_coat", "sample_jeans_dark", "sample_bag_beige", "sample_sneakers")));
        outfits.add(new Outfit("sample_outfit_fancy", "Soft tailoring", "Fancy", java.util.Arrays.asList("sample_blouse", "sample_jeans_light", "sample_bag_black", "sample_sandals")));
        outfits.add(new Outfit("sample_outfit_summer", "Blush summer", "Summer", java.util.Arrays.asList("sample_dress", "sample_sandals", "sample_bag_brown")));
        outfits.add(new Outfit("sample_outfit_sporty", "Weekend comfort", "Sporty", java.util.Arrays.asList("sample_pink_top", "sample_sweats", "sample_sneakers")));
        preferences.edit().putBoolean("sample_outfits_seeded", true).apply();
        return true;
    }

    public void save(ArrayList<WardrobeItem> items, ArrayList<Outfit> outfits) {
        try {
            JSONArray itemRows = new JSONArray();
            for (WardrobeItem item : items) {
                JSONObject row = new JSONObject();
                row.put("id", item.id); row.put("cat", item.category); row.put("name", item.name); row.put("path", item.imagePath); row.put("color", item.color); row.put("brand", item.brand);
                itemRows.put(row);
            }
            JSONArray outfitRows = new JSONArray();
            for (Outfit outfit : outfits) {
                JSONObject row = new JSONObject(); row.put("id", outfit.id); row.put("name", outfit.name); row.put("style", outfit.style);
                JSONArray ids = new JSONArray(); for (String id : outfit.itemIds) ids.put(id);
                row.put("ids", ids); outfitRows.put(row);
            }
            preferences.edit().putString("items", itemRows.toString()).putString("outfits", outfitRows.toString()).apply();
        } catch (Exception ignored) { }
    }
}
