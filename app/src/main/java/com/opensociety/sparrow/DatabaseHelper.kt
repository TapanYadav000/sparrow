package com.opensociety.sparrow

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_VERSION = 1
        const val DATABASE_NAME = "CollegeDatabase.db"
        const val TABLE_COLLEGE = "College"
        const val COLUMN_ID = "id"
        const val COLUMN_NAME = "name"
        const val COLUMN_APPROVED = "approved"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createCollegeTable = ("CREATE TABLE " + TABLE_COLLEGE + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_NAME + " TEXT,"
                + COLUMN_APPROVED + " INTEGER DEFAULT 1" + ")")
        db?.execSQL(createCollegeTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_COLLEGE")
        onCreate(db)
    }

    fun getAllApprovedColleges(): List<String> {
        val collegeList = mutableListOf<String>()
        val selectQuery = "SELECT $COLUMN_NAME FROM $TABLE_COLLEGE WHERE $COLUMN_APPROVED = 1"
        val db = this.readableDatabase
        val cursor: Cursor = db.rawQuery(selectQuery, null)
        if (cursor.moveToFirst()) {
            do {
                val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME))
                collegeList.add(name)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return collegeList
    }

    fun getApprovedCollegeByName(name: String): College? {
        val db = this.readableDatabase
        val selectQuery = "SELECT * FROM $TABLE_COLLEGE WHERE $COLUMN_NAME = ? AND $COLUMN_APPROVED = 1"
        val cursor = db.rawQuery(selectQuery, arrayOf(name))
        var college: College? = null
        if (cursor.moveToFirst()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
            val collegeName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME))
            college = College(id, collegeName, 1)
        }
        cursor.close()
        return college
    }

    data class College(val id: Int, val name: String, val approved: Int)
}

