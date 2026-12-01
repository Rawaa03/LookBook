package com.example.lookbook;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Locale;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Creates accounts, validates sign-in, and persists each account's profile in SQLite. */
final class UserAccountRepository implements AutoCloseable {
    private static final String SESSION_PREFERENCES = "lookbook_session";
    private static final String ACTIVE_USER_ID = "active_user_id";
    private static final int PASSWORD_ITERATIONS = 120_000;
    private static final int SALT_BYTES = 16;
    private static final String DEFAULT_BIO = "Add a little about your style";

    private final LookBookDatabase databaseHelper;
    private final SharedPreferences sessionPreferences;
    private final SecureRandom secureRandom = new SecureRandom();

    UserAccountRepository(Context context) {
        Context appContext = context.getApplicationContext();
        databaseHelper = new LookBookDatabase(appContext);
        sessionPreferences = appContext.getSharedPreferences(SESSION_PREFERENCES, Context.MODE_PRIVATE);
    }

    /** Creates a user row and returns its database ID, or -1 when the email is taken. */
    long createAccount(String name, String age, String email, String password) {
        ContentValues values = new ContentValues();
        values.put("name", name.trim());
        values.put("age", age.trim());
        values.put("email", normalizeEmail(email));
        values.put("password_hash", hashPassword(password));
        values.put("bio", DEFAULT_BIO);

        try {
            long userId=databaseHelper.getWritableDatabase().insertOrThrow(LookBookDatabase.USERS, null, values);
            return userId;
        } catch (SQLiteConstraintException duplicateEmail) {
            return -1;
        }
    }

    /** Returns the matching user ID, or -1 when the credentials do not match. */
    long authenticate(String email, String password) {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        try (Cursor cursor = database.query(LookBookDatabase.USERS,
                new String[]{"id", "password_hash"}, "email = ?",
                new String[]{normalizeEmail(email)}, null, null, null)) {
            if (!cursor.moveToFirst() || !verifyPassword(password, cursor.getString(1))) return -1;
            return cursor.getLong(0);
        }
    }

    Account loadAccount(long userId) {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        try (Cursor cursor = database.query(LookBookDatabase.USERS,
                new String[]{"id", "name", "age", "email", "bio", "avatar_path", "notifications_enabled"},
                "id = ? AND id != ?", new String[]{String.valueOf(userId),
                        String.valueOf(LookBookDatabase.LEGACY_USER_ID)}, null, null, null)) {
            if (!cursor.moveToFirst()) return null;
            return new Account(cursor.getLong(0), cursor.getString(1), cursor.getString(2),
                    cursor.getString(3), cursor.getString(4), cursor.getString(5), cursor.getInt(6) != 0);
        }
    }

    long activeUserId() {
        return sessionPreferences.getLong(ACTIVE_USER_ID, -1L);
    }

    void setActiveUserId(long userId) {
        sessionPreferences.edit().remove("daily_look_ids").putLong(ACTIVE_USER_ID, userId).apply();
    }

    void clearActiveUser() {
        sessionPreferences.edit().remove(ACTIVE_USER_ID).apply();
    }

    void updateProfile(long userId, String name, String age, String bio) {
        ContentValues values = new ContentValues();
        values.put("name", name.trim());
        values.put("age", age.trim());
        values.put("bio", bio.trim());
        updateUser(userId, values);
    }

    void updateAvatar(long userId, String path) {
        ContentValues values = new ContentValues();
        values.put("avatar_path", path);
        updateUser(userId, values);
    }

    void updateNotifications(long userId, boolean enabled) {
        ContentValues values = new ContentValues();
        values.put("notifications_enabled", enabled ? 1 : 0);
        updateUser(userId, values);
    }

    private void updateUser(long userId, ContentValues values) {
        databaseHelper.getWritableDatabase().update(LookBookDatabase.USERS, values,
                "id = ?", new String[]{String.valueOf(userId)});
    }

    private String hashPassword(String password) {
        byte[] salt = new byte[SALT_BYTES];
        secureRandom.nextBytes(salt);
        byte[] hash = derivePasswordHash(password, salt);
        return toHex(salt) + ":" + toHex(hash);
    }

    private boolean verifyPassword(String password, String storedValue) {
        if (storedValue == null) return false;
        String[] parts = storedValue.split(":", 2);
        if (parts.length != 2) return false;
        byte[] salt = fromHex(parts[0]);
        byte[] expected = fromHex(parts[1]);
        if (salt == null || expected == null) return false;
        return MessageDigest.isEqual(expected, derivePasswordHash(password, salt));
    }

    private byte[] derivePasswordHash(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, PASSWORD_ITERATIONS, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException error) {
            throw new IllegalStateException("Password hashing is unavailable", error);
        } finally {
            spec.clearPassword();
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String toHex(byte[] bytes) {
        StringBuilder value = new StringBuilder(bytes.length * 2);
        for (byte item : bytes) value.append(String.format(Locale.ROOT, "%02x", item & 0xff));
        return value.toString();
    }

    private byte[] fromHex(String value) {
        if (value.length() % 2 != 0) return null;
        byte[] bytes = new byte[value.length() / 2];
        try {
            for (int i = 0; i < bytes.length; i++) {
                bytes[i] = (byte) Integer.parseInt(value.substring(i * 2, i * 2 + 2), 16);
            }
            return bytes;
        } catch (NumberFormatException invalidHex) {
            return null;
        }
    }

    @Override
    public void close() {
        databaseHelper.close();
    }

    static final class Account {
        final long id;
        final String name;
        final String age;
        final String email;
        final String bio;
        final String avatarPath;
        final boolean notificationsEnabled;

        Account(long id, String name, String age, String email, String bio,
                String avatarPath, boolean notificationsEnabled) {
            this.id = id;
            this.name = name;
            this.age = age;
            this.email = email;
            this.bio = bio;
            this.avatarPath = avatarPath;
            this.notificationsEnabled = notificationsEnabled;
        }
    }
}
