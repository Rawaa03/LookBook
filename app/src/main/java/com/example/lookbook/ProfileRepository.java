package com.example.lookbook;

import android.content.Context;
import android.content.SharedPreferences;

/** Stores local profile details for the university demo; authentication remains separate. */
final class ProfileRepository {
    private final SharedPreferences preferences;

    ProfileRepository(Context context) {
        preferences = context.getApplicationContext().getSharedPreferences("lookbook_profile", Context.MODE_PRIVATE);
    }

    String name() { return preferences.getString("name", "Yasmine"); }
    String age() { return preferences.getString("age", "22"); }
    String email() { return preferences.getString("email", ""); }
    String bio() { return preferences.getString("bio", "Fashion Lover | Minimal Chic"); }
    String avatarPath() { return preferences.getString("avatar_path", null); }
    boolean notificationsEnabled() { return preferences.getBoolean("notifications", true); }

    void saveIdentity(String name, String age, String email) {
        preferences.edit().putString("name", name).putString("age", age).putString("email", email).apply();
    }

    void saveProfile(String name, String age) {
        preferences.edit().putString("name", name).putString("age", age).apply();
    }

    void saveProfile(String name, String age, String bio) {
        preferences.edit().putString("name", name).putString("age", age).putString("bio", bio).apply();
    }

    void saveAvatar(String path) { preferences.edit().putString("avatar_path", path).apply(); }
    void setNotificationsEnabled(boolean enabled) { preferences.edit().putBoolean("notifications", enabled).apply(); }
}
