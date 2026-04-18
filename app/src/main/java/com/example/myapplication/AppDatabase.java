package com.example.myapplication;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class AppDatabase extends SQLiteOpenHelper {

    private static final String DB_NAME    = "thankslatte.db";
    private static final int    DB_VERSION = 3;

    private static AppDatabase instance;

    public static AppDatabase get(Context ctx) {
        if (instance == null) instance = new AppDatabase(ctx.getApplicationContext());
        return instance;
    }

    public static void reset() {
        instance = null;
    }

    private AppDatabase(Context ctx) {
        super(ctx, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "fullName TEXT NOT NULL," +
            "email TEXT NOT NULL UNIQUE," +
            "password TEXT NOT NULL," +
            "phone TEXT," +
            "address TEXT)");

        db.execSQL("CREATE TABLE favorites (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "userId INTEGER NOT NULL," +
            "name TEXT NOT NULL," +
            "sub TEXT," +
            "price INTEGER," +
            "imageRes INTEGER," +
            "UNIQUE(userId, name))");

        db.execSQL("CREATE TABLE orders (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "userId INTEGER NOT NULL," +
            "orderId TEXT NOT NULL," +
            "date TEXT," +
            "total INTEGER," +
            "items TEXT," +
            "timestamp INTEGER)");
        db.execSQL("CREATE TABLE cart (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "userId INTEGER NOT NULL," +
            "name TEXT NOT NULL," +
            "size TEXT," +
            "price INTEGER," +
            "quantity INTEGER," +
            "imageRes INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE users ADD COLUMN phone TEXT");
            db.execSQL("ALTER TABLE users ADD COLUMN address TEXT");
        }
        if (oldVersion < 3) {
            // Ensure phone/address exist for any upgrade path
            try { db.execSQL("ALTER TABLE users ADD COLUMN phone TEXT"); } catch (Exception ignored) {}
            try { db.execSQL("ALTER TABLE users ADD COLUMN address TEXT"); } catch (Exception ignored) {}
            db.execSQL("CREATE TABLE IF NOT EXISTS cart (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "userId INTEGER NOT NULL," +
                "name TEXT NOT NULL," +
                "size TEXT," +
                "price INTEGER," +
                "quantity INTEGER," +
                "imageRes INTEGER)");
        }
    }
}
