package com.wd.roomfinderapp;





import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "RoomFinder.db";

    // Table Names
    public static final String TABLE_OWNERS = "owners";
    public static final String TABLE_SEEKERS = "seekers";

    // Column Names
    public static final String COL_ID = "ID";
    public static final String COL_USER = "USERNAME";
    public static final String COL_PASS = "PASSWORD";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Creates the Owner Table
        db.execSQL("CREATE TABLE " + TABLE_OWNERS + " (" + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_USER + " TEXT, " + COL_PASS + " TEXT)");
        // Creates the Seeker Table
        db.execSQL("CREATE TABLE " + TABLE_SEEKERS + " (" + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_USER + " TEXT, " + COL_PASS + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OWNERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SEEKERS);
        onCreate(db);
    }

    // REGISTRATION METHOD: Used by both Owner and Seeker registration files
    public boolean registerUser(String username, String password, String tableName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_USER, username);
        contentValues.put(COL_PASS, password);
        long result = db.insert(tableName, null, contentValues);
        return result != -1;
    }

    // LOGIN METHOD: Used by both Owner and Seeker login files
    public boolean checkUserLogin(String username, String password, String tableName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + tableName + " WHERE " + COL_USER + "=? AND " + COL_PASS + "=?", new String[]{username, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }
}