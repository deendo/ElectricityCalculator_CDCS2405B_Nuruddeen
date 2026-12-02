package com.example.electricitycalculator_cdcs2405b_nuruddeen;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ElectricityBills.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_BILLS = "bills";
    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNIT = "unit";
    public static final String COL_REBATE = "rebate";
    public static final String COL_TOTAL_CHARGES = "total_charges";
    public static final String COL_FINAL_COST = "final_cost";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_BILLS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MONTH + " TEXT, " +
                COL_UNIT + " INTEGER, " +
                COL_REBATE + " REAL, " +
                COL_TOTAL_CHARGES + " REAL, " +
                COL_FINAL_COST + " REAL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    // CREATE
    public boolean insertBill(String month, int unit, double rebate, double totalCharges, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNIT, unit);
        values.put(COL_REBATE, rebate);
        values.put(COL_TOTAL_CHARGES, totalCharges);
        values.put(COL_FINAL_COST, finalCost);
        long result = db.insert(TABLE_BILLS, null, values);
        return result != -1;
    }

    // READ ALL
    public Cursor getAllBills() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_BILLS + " ORDER BY " + COL_ID + " DESC", null);
    }

    // READ SINGLE RECORD
    public Cursor getBillById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_BILLS + " WHERE " + COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    // UPDATE
    public boolean updateBill(int id, String month, int unit, double rebate, double totalCharges, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNIT, unit);
        values.put(COL_REBATE, rebate);
        values.put(COL_TOTAL_CHARGES, totalCharges);
        values.put(COL_FINAL_COST, finalCost);
        int rows = db.update(TABLE_BILLS, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    // DELETE
    public boolean deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_BILLS, COL_ID + " = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }
}