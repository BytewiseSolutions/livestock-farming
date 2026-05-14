package com.example.relebohilemarupingfarmcaresystem.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.relebohilemarupingfarmcaresystem.util.PasswordHash;
import org.jetbrains.annotations.Nullable;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "farmcare_db";
    private static final int DATABASE_VERSION = 2;

    public DBHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE User (" +
                "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "first_name TEXT NOT NULL, " +
                "last_name TEXT NOT NULL, " +
                "email TEXT UNIQUE NOT NULL, " +
                "phone TEXT, " +
                "password TEXT NOT NULL, " +
                "role TEXT NOT NULL" +
                ")");

        db.execSQL("CREATE TABLE Animal (" +
                "animal_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "animal_name TEXT NOT NULL" +
                ")");

        db.execSQL("CREATE TABLE Location (" +
                "location_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "latitude REAL NOT NULL, " +
                "longitude REAL NOT NULL, " +
                "village_name TEXT" +
                ")");

        db.execSQL("CREATE TABLE Report (" +
                "report_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "animal_id INTEGER NOT NULL, " +
                "symptoms TEXT NOT NULL, " +
                "description TEXT, " +
                "number_affected INTEGER, " +
                "date_observed TEXT, " +
                "photo_path TEXT, " +
                "location_id INTEGER, " +
                "status TEXT DEFAULT 'Pending Review', " +
                "created_at TEXT DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(user_id) REFERENCES User(user_id), " +
                "FOREIGN KEY(animal_id) REFERENCES Animal(animal_id), " +
                "FOREIGN KEY(location_id) REFERENCES Location(location_id)" +
                ")");

        db.execSQL("CREATE TABLE Response (" +
                "response_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "report_id INTEGER NOT NULL, " +
                "vet_id INTEGER NOT NULL, " +
                "response_text TEXT NOT NULL, " +
                "response_date TEXT DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(report_id) REFERENCES Report(report_id), " +
                "FOREIGN KEY(vet_id) REFERENCES User(user_id)" +
                ")");

        db.execSQL("CREATE TABLE Alert (" +
                "alert_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "message TEXT NOT NULL, " +
                "created_by INTEGER NOT NULL, " +
                "created_at TEXT DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(created_by) REFERENCES User(user_id)" +
                ")");

        db.execSQL("CREATE TABLE Alert_Recipient (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "alert_id INTEGER NOT NULL, " +
                "user_id INTEGER NOT NULL, " +
                "FOREIGN KEY(alert_id) REFERENCES Alert(alert_id), " +
                "FOREIGN KEY(user_id) REFERENCES User(user_id)" +
                ")");

        insertDefaultAdmin(db);
        insertDefaultAnimals(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS Alert_Recipient");
        db.execSQL("DROP TABLE IF EXISTS Alert");
        db.execSQL("DROP TABLE IF EXISTS Response");
        db.execSQL("DROP TABLE IF EXISTS Report");
        db.execSQL("DROP TABLE IF EXISTS Location");
        db.execSQL("DROP TABLE IF EXISTS Animal");
        db.execSQL("DROP TABLE IF EXISTS User");
        onCreate(db);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        db.execSQL("PRAGMA foreign_keys=ON;");
    }

    private void insertDefaultAdmin(SQLiteDatabase db) {
        Cursor cursor = db.rawQuery("SELECT * FROM User WHERE email='admin@farmcare.com'", null);
        boolean exists = cursor.moveToFirst();
        cursor.close();
        if (!exists) {
            try {
                db.execSQL("INSERT INTO User(first_name, last_name, email, phone, password, role) " +
                        "VALUES ('System', 'Admin', 'admin@farmcare.com', '26600000000', '" +
                        PasswordHash.hash("admin123") + "', 'Admin')");
            } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
                throw new RuntimeException("Failed to hash admin password", e);
            }
        }
    }

    private void insertDefaultAnimals(SQLiteDatabase db) {
        String[] animals = {"Cattle", "Sheep", "Goat", "Poultry", "Horse", "Pig", "Dog", "Donkey"};
        for (String animal : animals) {
            db.execSQL("INSERT INTO Animal(animal_name) VALUES (?)", new Object[]{animal});
        }
    }

    public Cursor loginUser(String input) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM User WHERE email=? OR phone=?",
                new String[]{input, input}
        );
    }

    public boolean registerUser(String firstName, String lastName, String email,
                                String phone, String password, String role)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM User WHERE email=? OR phone=?", new String[]{email, phone});
        if (cursor.getCount() > 0) {
            cursor.close();
            return false;
        }
        cursor.close();
        db.execSQL("INSERT INTO User (first_name, last_name, email, phone, password, role) VALUES (?,?,?,?,?,?)",
                new Object[]{firstName, lastName, email, phone, PasswordHash.hash(password), role});
        return true;
    }

    public boolean resetPassword(String input, String newPassword)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM User WHERE email=? OR phone=?", new String[]{input, input});
        if (cursor.getCount() == 0) {
            cursor.close();
            return false;
        }
        cursor.close();
        db.execSQL("UPDATE User SET password=? WHERE email=? OR phone=?",
                new Object[]{PasswordHash.hash(newPassword), input, input});
        return true;
    }

    public Cursor getAllUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM User", null);
    }

    public boolean updateUser(int id, String first, String last, String email, String phone, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("UPDATE User SET first_name=?, last_name=?, email=?, phone=?, role=? WHERE user_id=?",
                new Object[]{first, last, email, phone, role, id});
        return true;
    }

    public void deleteUser(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM User WHERE user_id=?", new Object[]{userId});
    }

    private int getCount(String table) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + table, null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    public int getUserCount()   { return getCount("User"); }
    public int getReportCount() { return getCount("Report"); }
    public int getAlertCount()  { return getCount("Alert"); }
    public int getAnimalCount() { return getCount("Animal"); }

    public int getReportCountByStatus(int userId, String status) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c;
        if (userId == -1) {
            c = db.rawQuery("SELECT COUNT(*) FROM Report WHERE status=?", new String[]{status});
        } else {
            c = db.rawQuery("SELECT COUNT(*) FROM Report WHERE user_id=? AND status=?",
                    new String[]{String.valueOf(userId), status});
        }
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    public int getResponseCountByVet(int vetId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM Response WHERE vet_id=?",
                new String[]{String.valueOf(vetId)});
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    public Cursor getAnimals() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM Animal", null);
    }

    public long insertLocation(double latitude, double longitude, String villageName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("latitude", latitude);
        values.put("longitude", longitude);
        values.put("village_name", villageName);
        return db.insertOrThrow("Location", null, values);
    }

    public boolean insertReport(int userId, int animalId, String symptoms, String description,
                                int numberAffected, String dateObserved, String photoPath, long locationId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("INSERT INTO Report(user_id, animal_id, symptoms, description, number_affected, " +
                        "date_observed, photo_path, location_id) VALUES (?,?,?,?,?,?,?,?)",
                new Object[]{userId, animalId, symptoms, description, numberAffected,
                        dateObserved, photoPath, locationId});
        return true;
    }

    public Cursor getReportDetail(int reportId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT Report.report_id, Animal.animal_name, Report.symptoms, Report.description, " +
                        "Report.number_affected, Report.date_observed, Report.photo_path, " +
                        "Report.status, Report.created_at, " +
                        "Location.village_name, Location.latitude, Location.longitude " +
                        "FROM Report " +
                        "LEFT JOIN Animal ON Report.animal_id = Animal.animal_id " +
                        "LEFT JOIN Location ON Report.location_id = Location.location_id " +
                        "WHERE Report.report_id=?",
                new String[]{String.valueOf(reportId)}
        );
    }

    public Cursor getAllReports() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT Report.report_id, Animal.animal_name, Report.symptoms, Report.status, Report.created_at " +
                        "FROM Report " +
                        "JOIN Animal ON Report.animal_id = Animal.animal_id " +
                        "ORDER BY Report.created_at DESC",
                null
        );
    }

    public Cursor getReportsByUser(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT Report.report_id, Animal.animal_name, Report.symptoms, Report.status, Report.created_at " +
                        "FROM Report " +
                        "JOIN Animal ON Report.animal_id = Animal.animal_id " +
                        "WHERE Report.user_id=? " +
                        "ORDER BY Report.created_at DESC",
                new String[]{String.valueOf(userId)}
        );
    }

    public boolean insertAlert(String title, String message, int createdBy) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("INSERT INTO Alert(title, message, created_by) VALUES (?,?,?)",
                new Object[]{title, message, createdBy});
        return true;
    }

    public Cursor getAllAlerts() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT Alert.alert_id, Alert.title, Alert.message, Alert.created_at, User.first_name, User.last_name " +
                        "FROM Alert " +
                        "JOIN User ON Alert.created_by = User.user_id " +
                        "ORDER BY Alert.created_at DESC",
                null
        );
    }

    public void deleteAlert(int alertId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM Alert WHERE alert_id=?", new Object[]{alertId});
    }

    public boolean insertResponse(int reportId, int vetId, String responseText) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("INSERT INTO Response(report_id, vet_id, response_text) VALUES (?,?,?)",
                new Object[]{reportId, vetId, responseText});
        return true;
    }

    public Cursor getResponsesForReport(int reportId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT Response.response_text, Response.response_date, User.first_name, User.last_name " +
                        "FROM Response " +
                        "JOIN User ON Response.vet_id = User.user_id " +
                        "WHERE Response.report_id=? " +
                        "ORDER BY Response.response_date DESC",
                new String[]{String.valueOf(reportId)}
        );
    }

    public Cursor getLatestAlert() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT alert_id, title, message FROM Alert ORDER BY alert_id DESC LIMIT 1", null);
    }

    public Cursor getResponsesByVet(int vetId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT Response.response_id, Animal.animal_name, Report.symptoms, " +
                        "Response.response_text, Response.response_date, Report.status, Report.report_id " +
                        "FROM Response " +
                        "JOIN Report ON Response.report_id = Report.report_id " +
                        "JOIN Animal ON Report.animal_id = Animal.animal_id " +
                        "WHERE Response.vet_id=? " +
                        "ORDER BY Response.response_date DESC",
                new String[]{String.valueOf(vetId)}
        );
    }

    public int getFarmerIdForReport(int reportId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT user_id FROM Report WHERE report_id=?",
                new String[]{String.valueOf(reportId)});
        int userId = -1;
        if (c.moveToFirst()) userId = c.getInt(0);
        c.close();
        return userId;
    }

    public boolean updateReportStatus(int reportId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("UPDATE Report SET status=? WHERE report_id=?", new Object[]{status, reportId});
        return true;
    }
}
