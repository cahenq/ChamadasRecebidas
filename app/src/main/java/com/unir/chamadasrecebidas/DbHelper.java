package com.unir.chamadasrecebidas;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;

import static com.unir.chamadasrecebidas.DbContract.CALL_COUNT;
import static com.unir.chamadasrecebidas.DbContract.CONTACT_NAME;
import static com.unir.chamadasrecebidas.DbContract.ID;
import static com.unir.chamadasrecebidas.DbContract.INCOMING_NUMBER;
import static com.unir.chamadasrecebidas.DbContract.TABLE_NAME;

public class DbHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "chamadas.db";
    private static final int DATABASE_VERSION = 2;
    private static final String RINGING_NUMBERS = "ringingNumbers";
    private static final String UNKNOWN_NAME = "Desconhecido";

    public DbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_NAME
                + " (" + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + INCOMING_NUMBER + " TEXT NOT NULL UNIQUE, "
                + CONTACT_NAME + " TEXT NOT NULL, "
                + CALL_COUNT + " INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE " + RINGING_NUMBERS
                + " (" + INCOMING_NUMBER + " TEXT NOT NULL PRIMARY KEY)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion == 1) {
            String oldTable = TABLE_NAME + "_old";
            db.execSQL("ALTER TABLE " + TABLE_NAME + " RENAME TO " + oldTable);
            onCreate(db);
            db.execSQL("INSERT INTO " + TABLE_NAME + " (" + ID + ", " + INCOMING_NUMBER
                            + ", " + CONTACT_NAME + ", " + CALL_COUNT + ") "
                            + "SELECT MIN(" + ID + "), TRIM(" + INCOMING_NUMBER + "), ?, COUNT(*) "
                            + "FROM " + oldTable + " WHERE TRIM(" + INCOMING_NUMBER + ") <> '' "
                            + "GROUP BY TRIM(" + INCOMING_NUMBER + ")",
                    new String[]{UNKNOWN_NAME});
            db.execSQL("DROP TABLE " + oldTable);
        }
    }

    public boolean addNumber(String number, SQLiteDatabase db) {
        db.beginTransaction();
        try {
            ContentValues ringing = new ContentValues();
            ringing.put(INCOMING_NUMBER, number);
            if (db.insertWithOnConflict(RINGING_NUMBERS, null, ringing, SQLiteDatabase.CONFLICT_IGNORE) == -1) {
                return false;
            }

            int updated;
            try (SQLiteStatement increment = db.compileStatement(
                    "UPDATE " + TABLE_NAME + " SET " + CALL_COUNT + " = " + CALL_COUNT + " + 1"
                            + " WHERE " + INCOMING_NUMBER + " = ?")) {
                increment.bindString(1, number);
                updated = increment.executeUpdateDelete();
            }

            if (updated == 0) {
                ContentValues entry = new ContentValues();
                entry.put(INCOMING_NUMBER, number);
                entry.put(CONTACT_NAME, UNKNOWN_NAME);
                entry.put(CALL_COUNT, 1);
                db.insertOrThrow(TABLE_NAME, null, entry);
            }

            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public void clearRingingNumbers() {
        getWritableDatabase().delete(RINGING_NUMBERS, null, null);
    }

    public Cursor readNumber(SQLiteDatabase db) {
        String[] projection = {ID, INCOMING_NUMBER, CONTACT_NAME, CALL_COUNT};
        return db.query(TABLE_NAME, projection, null, null, null, null, ID);
    }

    public void updateName(long id, String name) {
        ContentValues values = new ContentValues();
        values.put(CONTACT_NAME, name);
        getWritableDatabase().update(TABLE_NAME, values, ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void deleteNumber(long id) {
        getWritableDatabase().delete(TABLE_NAME, ID + " = ?", new String[]{String.valueOf(id)});
    }
}
