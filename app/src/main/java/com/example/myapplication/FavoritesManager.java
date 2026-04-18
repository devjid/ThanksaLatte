package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

public class FavoritesManager {

    public static class FavoriteItem {
        public String name;
        public String sub;
        public int price;
        public int imageRes;

        public FavoriteItem(String name, String sub, int price, int imageRes) {
            this.name     = name;
            this.sub      = sub;
            this.price    = price;
            this.imageRes = imageRes;
        }
    }

    public interface FavoritesCallback {
        void onResult(List<FavoriteItem> items);
    }

    public static boolean isFavorite(Context ctx, String name) {
        int userId = SessionManager.getUserId(ctx);
        if (userId == -1) return false;
        SQLiteDatabase db = AppDatabase.get(ctx).getReadableDatabase();
        Cursor c = db.rawQuery(
            "SELECT id FROM favorites WHERE userId=? AND name=?",
            new String[]{String.valueOf(userId), name});
        boolean found = c.moveToFirst();
        c.close();
        return found;
    }

    public static void toggleFavorite(Context ctx, String name, String sub, int price, int imageRes) {
        int userId = SessionManager.getUserId(ctx);
        if (userId == -1) return;
        SQLiteDatabase db = AppDatabase.get(ctx).getWritableDatabase();
        if (isFavorite(ctx, name)) {
            db.delete("favorites", "userId=? AND name=?",
                new String[]{String.valueOf(userId), name});
        } else {
            ContentValues cv = new ContentValues();
            cv.put("userId", userId);
            cv.put("name", name);
            cv.put("sub", sub);
            cv.put("price", price);
            cv.put("imageRes", imageRes);
            db.insertOrThrow("favorites", null, cv);
        }
    }

    public static void getFavorites(Context ctx, FavoritesCallback cb) {
        int userId = SessionManager.getUserId(ctx);
        List<FavoriteItem> result = new ArrayList<>();
        if (userId == -1) { cb.onResult(result); return; }
        SQLiteDatabase db = AppDatabase.get(ctx).getReadableDatabase();
        Cursor c = db.rawQuery(
            "SELECT name, sub, price, imageRes FROM favorites WHERE userId=?",
            new String[]{String.valueOf(userId)});
        while (c.moveToNext()) {
            result.add(new FavoriteItem(c.getString(0), c.getString(1), c.getInt(2), c.getInt(3)));
        }
        c.close();
        cb.onResult(result);
    }
}
