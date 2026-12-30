package com.example.fitzonegym;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

// DatabaseHelper creates the GymDB.db database and holds all SQL operations
public class DatabaseHelper extends SQLiteOpenHelper {

    public DatabaseHelper(Context context) {
        super(context, "GymDB.db", null, 1);
    }

    // Turn on foreign keys so a payment cannot use a member ID that does not exist
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    // Creates the three tables the first time the app runs
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "user_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "full_name TEXT NOT NULL," +
                "username TEXT NOT NULL UNIQUE," +
                "password TEXT NOT NULL," +
                "role TEXT NOT NULL)");

        db.execSQL("CREATE TABLE members (" +
                "member_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "phone TEXT NOT NULL," +
                "age INTEGER NOT NULL," +
                "plan TEXT NOT NULL)");

        db.execSQL("CREATE TABLE payments (" +
                "payment_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "member_id INTEGER NOT NULL," +
                "months INTEGER NOT NULL," +
                "total REAL NOT NULL," +
                "FOREIGN KEY(member_id) REFERENCES members(member_id) " +
                "ON DELETE CASCADE)");

        // Default administrator account (username: admin, password: admin123)
        db.execSQL("INSERT INTO users (full_name, username, password, role) " +
                "VALUES ('Administrator', 'admin', 'admin123', 'admin')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS payments");
        db.execSQL("DROP TABLE IF EXISTS members");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    // ---------- Users (register and login) ----------

    public boolean insertUser(String fullName, String username, String password) {
        ContentValues values = new ContentValues();
        values.put("full_name", fullName);
        values.put("username", username);
        values.put("password", password);
        values.put("role", "member");
        return getWritableDatabase().insert("users", null, values) != -1;
    }

    // Returns true if the username is already used
    public boolean usernameExists(String username) {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT user_id FROM users WHERE username = ?",
                new String[]{username});
        boolean found = cursor.moveToFirst();
        cursor.close();
        return found;
    }

    // Returns the role (admin or member) if the login is correct, otherwise null
    public String checkLogin(String username, String password) {
        String role = null;
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT role FROM users WHERE username = ? AND password = ?",
                new String[]{username, password});
        if (cursor.moveToFirst()) {
            role = cursor.getString(0);
        }
        cursor.close();
        return role;
    }

    // ---------- Members (INSERT, UPDATE, DELETE, REPORT) ----------

    public boolean insertMember(String name, String phone, int age, String plan) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("phone", phone);
        values.put("age", age);
        values.put("plan", plan);
        return getWritableDatabase().insert("members", null, values) != -1;
    }

    // Returns a cursor with the one member that has this ID
    public Cursor getMember(String id) {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM members WHERE member_id = ?",
                new String[]{id});
    }

    public Cursor getAllMembers() {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM members ORDER BY member_id", null);
    }

    public boolean updateMember(String id, String name, String phone,
                                int age, String plan) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("phone", phone);
        values.put("age", age);
        values.put("plan", plan);
        return getWritableDatabase().update("members", values,
                "member_id = ?", new String[]{id}) > 0;
    }

    public boolean deleteMember(String id) {
        return getWritableDatabase().delete("members",
                "member_id = ?", new String[]{id}) > 0;
    }

    // ---------- Payments (transaction) ----------

    public boolean insertPayment(int memberId, int months, double total) {
        ContentValues values = new ContentValues();
        values.put("member_id", memberId);
        values.put("months", months);
        values.put("total", total);
        return getWritableDatabase().insert("payments", null, values) != -1;
    }

    // INNER JOIN shows the member name together with each payment
    public Cursor getAllPayments() {
        return getReadableDatabase().rawQuery(
                "SELECT payments.payment_id, members.name, payments.months, payments.total " +
                "FROM payments INNER JOIN members " +
                "ON payments.member_id = members.member_id " +
                "ORDER BY payments.payment_id", null);
    }
}
