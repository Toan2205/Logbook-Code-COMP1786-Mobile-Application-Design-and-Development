package com.example.contactdatabase;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "contacts.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_CONTACTS = "contacts";
    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_DOB = "date_of_birth";
    private static final String COL_EMAIL = "email";
    private static final String COL_AVATAR = "avatar_name";

    public DatabaseHelper(Context context) { super(context, DATABASE_NAME, null, DATABASE_VERSION); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_CONTACTS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT NOT NULL, " + COL_DOB + " TEXT NOT NULL, " +
                COL_EMAIL + " TEXT NOT NULL, " + COL_AVATAR + " TEXT NOT NULL)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTACTS);
        onCreate(db);
    }

    private ContentValues valuesFor(Contact contact) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, contact.getName());
        values.put(COL_DOB, contact.getDateOfBirth());
        values.put(COL_EMAIL, contact.getEmail());
        values.put(COL_AVATAR, contact.getAvatarName());
        return values;
    }

    public long insertContact(Contact contact) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_CONTACTS, null, valuesFor(contact));
    }

    public List<Contact> getAllContacts() {
        List<Contact> contacts = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_CONTACTS, null, null, null, null, null, COL_NAME + " COLLATE NOCASE ASC")) {
            int idIndex = cursor.getColumnIndexOrThrow(COL_ID);
            int nameIndex = cursor.getColumnIndexOrThrow(COL_NAME);
            int dobIndex = cursor.getColumnIndexOrThrow(COL_DOB);
            int emailIndex = cursor.getColumnIndexOrThrow(COL_EMAIL);
            int avatarIndex = cursor.getColumnIndexOrThrow(COL_AVATAR);
            while (cursor.moveToNext()) {
                contacts.add(new Contact(cursor.getInt(idIndex), cursor.getString(nameIndex),
                        cursor.getString(dobIndex), cursor.getString(emailIndex), cursor.getString(avatarIndex)));
            }
        }
        return contacts;
    }

    public int updateContact(Contact contact) {
        return getWritableDatabase().update(TABLE_CONTACTS, valuesFor(contact), COL_ID + " = ?",
                new String[]{String.valueOf(contact.getId())});
    }

    public int deleteContact(int id) {
        return getWritableDatabase().delete(TABLE_CONTACTS, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }
}
