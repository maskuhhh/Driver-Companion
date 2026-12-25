package id.drivercompanion.app

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class Db(context: Context) : SQLiteOpenHelper(context, "driver_companion.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE orders(id INTEGER PRIMARY KEY AUTOINCREMENT, amount REAL NOT NULL, note TEXT, created_at INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE expenses(id INTEGER PRIMARY KEY AUTOINCREMENT, amount REAL NOT NULL, category TEXT, note TEXT, created_at INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE gps_points(id INTEGER PRIMARY KEY AUTOINCREMENT, lat REAL NOT NULL, lon REAL NOT NULL, accuracy REAL, speed REAL, created_at INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE sessions(id INTEGER PRIMARY KEY AUTOINCREMENT, started_at INTEGER NOT NULL, ended_at INTEGER)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
    fun add(table: String, amount: Double, note: String, category: String = "") {
        val values = ContentValues().apply {
            put("amount", amount); put("note", note); put("created_at", System.currentTimeMillis())
            if (table == "expenses") put("category", category)
        }
        writableDatabase.insert(table, null, values)
    }
    fun addPoint(lat: Double, lon: Double, accuracy: Float, speed: Float) {
        val v = ContentValues().apply { put("lat",lat); put("lon",lon); put("accuracy",accuracy); put("speed",speed); put("created_at",System.currentTimeMillis()) }
        writableDatabase.insert("gps_points", null, v)
    }
    fun total(table: String): Double = readableDatabase.rawQuery("SELECT COALESCE(SUM(amount),0) FROM $table", null).use { if(it.moveToFirst()) it.getDouble(0) else 0.0 }
    fun count(table: String): Int = readableDatabase.rawQuery("SELECT COUNT(*) FROM $table", null).use { if(it.moveToFirst()) it.getInt(0) else 0 }
    fun latest(table: String, limit: Int = 30): List<String> {
        val cols = if(table == "orders") "amount,note,created_at" else "amount,category,created_at"
        return readableDatabase.rawQuery("SELECT $cols FROM $table ORDER BY created_at DESC LIMIT $limit", null).use { c ->
            buildList { while(c.moveToNext()) add("Rp${c.getDouble(0).toLong()} • ${c.getString(1) ?: ""} • ${java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale("id","ID")).format(java.util.Date(c.getLong(2)))}") }
        }
    }
    fun tripPoints(): Int = count("gps_points")
}
