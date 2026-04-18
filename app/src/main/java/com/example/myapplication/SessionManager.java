package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREFS = "session";

    public static void login(Context ctx, int userId, String fullName) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("userId", userId)
            .putString("fullName", fullName)
            .putBoolean("loggedIn", true)
            .apply();
    }

    public static void logout(Context ctx) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .clear().apply();
        AppDatabase.reset();
    }

    public static boolean isLoggedIn(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("loggedIn", false);
    }

    public static int getUserId(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt("userId", -1);
    }

    public static String getFullName(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("fullName", "User");
    }

    public static void updateFullName(Context ctx, String name) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("fullName", name).apply();
    }

    public static void savePhotoUri(Context ctx, String uri) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("photoUri_" + getUserId(ctx), uri).apply();
    }

    public static String getPhotoUri(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("photoUri_" + getUserId(ctx), null);
    }
}
