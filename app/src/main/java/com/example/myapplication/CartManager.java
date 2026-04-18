package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

public class CartManager {

    public static class CartItem {
        public String name;
        public String size;
        public int price;
        public int quantity;
        public int imageRes;

        public CartItem(String name, String size, int price, int imageRes) {
            this.name     = name;
            this.size     = size;
            this.price    = price;
            this.quantity = 1;
            this.imageRes = imageRes;
        }
    }

    private static CartManager instance;

    public static CartManager getInstance() {
        if (instance == null) instance = new CartManager();
        return instance;
    }

    public void addItem(Context ctx, String name, String size, int price, int imageRes) {
        int userId = SessionManager.getUserId(ctx);
        SQLiteDatabase db = AppDatabase.get(ctx).getWritableDatabase();

        Cursor c = db.rawQuery(
            "SELECT id, quantity FROM cart WHERE userId=? AND name=? AND size=?",
            new String[]{String.valueOf(userId), name, size});
        if (c.moveToFirst()) {
            int id  = c.getInt(0);
            int qty = c.getInt(1) + 1;
            ContentValues cv = new ContentValues();
            cv.put("quantity", qty);
            db.update("cart", cv, "id=?", new String[]{String.valueOf(id)});
        } else {
            ContentValues cv = new ContentValues();
            cv.put("userId",   userId);
            cv.put("name",     name);
            cv.put("size",     size);
            cv.put("price",    price);
            cv.put("quantity", 1);
            cv.put("imageRes", imageRes);
            db.insert("cart", null, cv);
        }
        c.close();
    }

    public List<CartItem> getItems(Context ctx) {
        int userId = SessionManager.getUserId(ctx);
        List<CartItem> result = new ArrayList<>();
        SQLiteDatabase db = AppDatabase.get(ctx).getReadableDatabase();
        Cursor c = db.rawQuery(
            "SELECT name, size, price, quantity, imageRes FROM cart WHERE userId=?",
            new String[]{String.valueOf(userId)});
        while (c.moveToNext()) {
            CartItem item = new CartItem(c.getString(0), c.getString(1), c.getInt(2), c.getInt(4));
            item.quantity = c.getInt(3);
            result.add(item);
        }
        c.close();
        return result;
    }

    public void incrementItem(Context ctx, int index) {
        List<CartItem> items = getItems(ctx);
        if (index < 0 || index >= items.size()) return;
        CartItem item = items.get(index);
        int userId = SessionManager.getUserId(ctx);
        SQLiteDatabase db = AppDatabase.get(ctx).getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("quantity", item.quantity + 1);
        db.update("cart", cv, "userId=? AND name=? AND size=?",
            new String[]{String.valueOf(userId), item.name, item.size});
    }

    public void decrementItem(Context ctx, int index) {
        List<CartItem> items = getItems(ctx);
        if (index < 0 || index >= items.size()) return;
        CartItem item = items.get(index);
        int userId = SessionManager.getUserId(ctx);
        SQLiteDatabase db = AppDatabase.get(ctx).getWritableDatabase();
        if (item.quantity > 1) {
            ContentValues cv = new ContentValues();
            cv.put("quantity", item.quantity - 1);
            db.update("cart", cv, "userId=? AND name=? AND size=?",
                new String[]{String.valueOf(userId), item.name, item.size});
        } else {
            db.delete("cart", "userId=? AND name=? AND size=?",
                new String[]{String.valueOf(userId), item.name, item.size});
        }
    }

    public int getTotal(Context ctx) {
        int total = 0;
        for (CartItem item : getItems(ctx)) total += item.price * item.quantity;
        return total;
    }

    public int getCount(Context ctx) {
        int count = 0;
        for (CartItem item : getItems(ctx)) count += item.quantity;
        return count;
    }

    public void clear(Context ctx) {
        int userId = SessionManager.getUserId(ctx);
        AppDatabase.get(ctx).getWritableDatabase()
            .delete("cart", "userId=?", new String[]{String.valueOf(userId)});
    }
}
