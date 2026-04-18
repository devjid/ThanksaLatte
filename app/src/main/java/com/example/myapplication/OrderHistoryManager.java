package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderHistoryManager {

    public static class Order {
        public String orderId;
        public String date;
        public int total;
        public List<String> itemSummaries;
        public long timestamp;

        public Order(String orderId, String date, int total, List<String> itemSummaries, long timestamp) {
            this.orderId       = orderId;
            this.date          = date;
            this.total         = total;
            this.itemSummaries = itemSummaries;
            this.timestamp     = timestamp;
        }

        public String getStatus() {
            long mins = (System.currentTimeMillis() - timestamp) / 60000;
            if (mins < 2)  return "Pending";
            if (mins < 7)  return "Preparing";
            if (mins < 15) return "Ready";
            return "Delivered";
        }
    }

    public interface OrdersCallback {
        void onResult(List<Order> orders);
    }

    public static void saveOrder(Context ctx, List<CartManager.CartItem> items, int total) {
        int userId = SessionManager.getUserId(ctx);
        if (userId == -1) return;

        String orderId = "ORD-" + System.currentTimeMillis();
        String date    = new SimpleDateFormat("MMM dd, yyyy  hh:mm a", Locale.getDefault()).format(new Date());

        List<String> summaries = new ArrayList<>();
        for (CartManager.CartItem item : items)
            summaries.add(item.name + " x" + item.quantity + " (" + item.size + ")");

        ContentValues cv = new ContentValues();
        cv.put("userId", userId);
        cv.put("orderId", orderId);
        cv.put("date", date);
        cv.put("total", total);
        cv.put("items", String.join("||", summaries));
        cv.put("timestamp", System.currentTimeMillis());

        AppDatabase.get(ctx).getWritableDatabase().insert("orders", null, cv);
    }

    public static void getOrders(Context ctx, OrdersCallback cb) {
        int userId = SessionManager.getUserId(ctx);
        List<Order> result = new ArrayList<>();
        if (userId == -1) { cb.onResult(result); return; }

        Cursor c = AppDatabase.get(ctx).getReadableDatabase().rawQuery(
            "SELECT orderId, date, total, items, timestamp FROM orders WHERE userId=? ORDER BY timestamp DESC",
            new String[]{String.valueOf(userId)});

        while (c.moveToNext()) {
            String itemsStr = c.getString(3);
            List<String> summaries = itemsStr != null && !itemsStr.isEmpty()
                ? Arrays.asList(itemsStr.split("\\|\\|"))
                : new ArrayList<>();
            result.add(new Order(c.getString(0), c.getString(1), c.getInt(2), summaries, c.getLong(4)));
        }
        c.close();
        cb.onResult(result);
    }

    public static void clearHistory(Context ctx) {
        int userId = SessionManager.getUserId(ctx);
        if (userId == -1) return;
        AppDatabase.get(ctx).getWritableDatabase()
            .delete("orders", "userId=?", new String[]{String.valueOf(userId)});
    }
}
