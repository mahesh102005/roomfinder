package com.wd.roomfinderapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class OwnerAddDatabase extends SQLiteOpenHelper {

    private static final String DB_NAME = "owner_properties.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE = "properties";

    public OwnerAddDatabase(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE " + TABLE + "(" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "name TEXT," +
                        "rooms TEXT," +
                        "rent TEXT," +
                        "location TEXT," +
                        "image TEXT)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    public boolean insertProperty(String name, String rooms, String rent, String location, String image) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("rooms", rooms);
        cv.put("rent", rent);
        cv.put("location", location);
        cv.put("image", image);
        return db.insert(TABLE, null, cv) != -1;
    }

    public ArrayList<PropertyModel> getAllProperties() {
        ArrayList<PropertyModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE + " ORDER BY id DESC", null);

        if (c.moveToFirst()) {
            do {
                list.add(new PropertyModel(
                        c.getString(1),
                        c.getString(2),
                        c.getString(3),
                        c.getString(4),
                        c.getString(5)
                ));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    // ================= ADDED METHOD (NO EXISTING CODE CHANGED) =================
    public ArrayList<PropertyModel> searchByLocation(String location) {
        ArrayList<PropertyModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT * FROM " + TABLE + " WHERE location LIKE ? ORDER BY id DESC",
                new String[]{"%" + location + "%"}
        );

        if (c.moveToFirst()) {
            do {
                list.add(new PropertyModel(
                        c.getString(1),
                        c.getString(2),
                        c.getString(3),
                        c.getString(4),
                        c.getString(5)
                ));
            } while (c.moveToNext());
        }

        c.close();
        return list;
    }
}
