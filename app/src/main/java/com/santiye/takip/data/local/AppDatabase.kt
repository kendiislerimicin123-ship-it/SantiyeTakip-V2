package com.santiye.takip.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.santiye.takip.data.local.dao.*
import com.santiye.takip.data.local.entity.*

@Database(
    entities = [
        SiteEntity::class,
        WorkerEntity::class,
        AttendanceEntity::class,
        AdvanceEntity::class,
        MaterialEntity::class,
        WaybillEntity::class,
        ExpenseEntity::class,
        SitePhotoEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun siteDao(): SiteDao
    abstract fun workerDao(): WorkerDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun advanceDao(): AdvanceDao
    abstract fun materialDao(): MaterialDao
    abstract fun waybillDao(): WaybillDao
    abstract fun expenseDao(): ExpenseDao  // ← EKLENDİ
    abstract fun sitePhotoDao(): SitePhotoDao

    companion object {
        const val DATABASE_NAME = "santiye_takip_db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE workers ADD COLUMN team TEXT NOT NULL DEFAULT 'Genel'"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE attendance ADD COLUMN isLocked INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS sites (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        location TEXT NOT NULL DEFAULT '',
                        description TEXT NOT NULL DEFAULT '',
                        isActive INTEGER NOT NULL DEFAULT 1,
                        createdAt INTEGER NOT NULL
                    )
                """)
                database.execSQL("""
                    INSERT INTO sites (name, location, description, isActive, createdAt)
                    VALUES ('Varsayilan Santiye', '', '', 1, ${System.currentTimeMillis()})
                """)
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS workers_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        siteId INTEGER NOT NULL DEFAULT 1,
                        firstName TEXT NOT NULL,
                        lastName TEXT NOT NULL,
                        jobTitle TEXT NOT NULL,
                        dailyWage REAL NOT NULL,
                        monthlyWage REAL NOT NULL DEFAULT 0,
                        phone TEXT NOT NULL DEFAULT '',
                        team TEXT NOT NULL DEFAULT 'Genel',
                        isActive INTEGER NOT NULL DEFAULT 1,
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY (siteId) REFERENCES sites(id) ON DELETE CASCADE
                    )
                """)
                database.execSQL("""
                    INSERT INTO workers_new
                    SELECT id, 1, firstName, lastName, jobTitle, dailyWage, 0, phone, team, isActive, createdAt
                    FROM workers
                """)
                database.execSQL("DROP TABLE workers")
                database.execSQL("ALTER TABLE workers_new RENAME TO workers")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_workers_siteId ON workers(siteId)")
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS materials_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        siteId INTEGER NOT NULL DEFAULT 1,
                        name TEXT NOT NULL,
                        unit TEXT NOT NULL,
                        currentStock REAL NOT NULL DEFAULT 0.0,
                        lowStockThreshold REAL NOT NULL DEFAULT 10.0,
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY (siteId) REFERENCES sites(id) ON DELETE CASCADE
                    )
                """)
                database.execSQL("""
                    INSERT INTO materials_new
                    SELECT id, 1, name, unit, currentStock, lowStockThreshold, createdAt
                    FROM materials
                """)
                database.execSQL("DROP TABLE materials")
                database.execSQL("ALTER TABLE materials_new RENAME TO materials")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_materials_siteId ON materials(siteId)")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE materials ADD COLUMN category TEXT NOT NULL DEFAULT 'Genel'"
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS expenses (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        siteId INTEGER NOT NULL,
                        date TEXT NOT NULL,
                        amount REAL NOT NULL,
                        description TEXT NOT NULL,
                        category TEXT NOT NULL DEFAULT 'DIGER',
                        photoPath TEXT,
                        createdAt INTEGER NOT NULL
                    )
                """)
            }
        }
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE sites ADD COLUMN latitude REAL NOT NULL DEFAULT 0.0")
                database.execSQL("ALTER TABLE sites ADD COLUMN longitude REAL NOT NULL DEFAULT 0.0")
            }
        }
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
            CREATE TABLE IF NOT EXISTS site_photos (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                siteId INTEGER NOT NULL,
                date TEXT NOT NULL,
                photoPath TEXT NOT NULL,
                description TEXT NOT NULL DEFAULT '',
                createdAt INTEGER NOT NULL
            )
        """)
            }
        }
    }
}