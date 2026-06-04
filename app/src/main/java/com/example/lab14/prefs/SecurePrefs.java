package com.example.lab14.prefs;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

public final class SecurePrefs {

    private static final String PREFS_NAME = "secure_prefs";
    private static final String KEY_API_TOKEN = "secure_api_token";
    private static final String KEY_TOKEN_CREATED_AT = "secure_api_token_created_at";

    private SecurePrefs() {}

    private static SharedPreferences securePrefs(Context context) throws Exception {
        MasterKey masterKey = new MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();

        return EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );
    }

    public static void saveToken(Context context, String token) throws Exception {
        securePrefs(context)
                .edit()
                .putString(KEY_API_TOKEN, token)
                .putLong(KEY_TOKEN_CREATED_AT, System.currentTimeMillis())
                .apply();
    }

    public static String loadToken(Context context) throws Exception {
        return securePrefs(context).getString(KEY_API_TOKEN, "");
    }

    public static int tokenLength(Context context) throws Exception {
        String token = loadToken(context);
        return token == null ? 0 : token.length();
    }

    public static boolean isTokenExpired(Context context, long maxAgeMillis) throws Exception {
        long createdAt = securePrefs(context).getLong(KEY_TOKEN_CREATED_AT, 0L);

        if (createdAt == 0L) {
            return true;
        }

        long age = System.currentTimeMillis() - createdAt;
        return age > maxAgeMillis;
    }

    public static void clear(Context context) throws Exception {
        securePrefs(context).edit().clear().apply();
    }
}