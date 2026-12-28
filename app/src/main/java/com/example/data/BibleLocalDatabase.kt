package com.example.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Base de datos SQLite local unificada para "Biblia" y "Comparar Versiculo".
 * Indexa todos los versículos por (version_code, book_number 1..66, chapter, verse).
 */
class BibleLocalDatabase(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    private val dbLock = Any()

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_VERSIONS (
                version_code TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                verse_count INTEGER NOT NULL DEFAULT 0,
                updated_at INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_VERSES (
                version_code TEXT NOT NULL,
                book_number INTEGER NOT NULL,
                chapter INTEGER NOT NULL,
                verse INTEGER NOT NULL,
                text TEXT NOT NULL,
                PRIMARY KEY (version_code, book_number, chapter, verse)
            )
            """.trimIndent()
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS idx_bible_verses_chapter ON $TABLE_VERSES(version_code, book_number, chapter)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        onCreate(db)
    }

    fun getSeededVerseCounts(): Map<String, Int> = synchronized(dbLock) {
        val db = readableDatabase
        val result = linkedMapOf<String, Int>()
        db.rawQuery("SELECT version_code, verse_count FROM $TABLE_VERSIONS", null).use { cursor ->
            while (cursor.moveToNext()) {
                val code = cursor.getString(0)
                val count = cursor.getInt(1)
                result[code] = count
            }
        }
        result
    }

    fun replaceVersionBooks(
        versionCode: String,
        versionName: String,
        books: BibleBookTextMap
    ) = synchronized(dbLock) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABLE_VERSES, "version_code = ?", arrayOf(versionCode))

            db.compileStatement(
                "INSERT OR REPLACE INTO $TABLE_VERSES(version_code, book_number, chapter, verse, text) VALUES (?, ?, ?, ?, ?)"
            ).use { insertVerse ->
                var count = 0
                books.forEach { (rawBook, chapters) ->
                    val bookNum = BibleCatalog.bookNumber(rawBook) ?: return@forEach
                    chapters.forEach { (chapter, verses) ->
                        verses.forEach { (verse, text) ->
                            if (chapter > 0 && verse > 0 && text.isNotBlank()) {
                                insertVerse.clearBindings()
                                insertVerse.bindString(1, versionCode)
                                insertVerse.bindLong(2, bookNum.toLong())
                                insertVerse.bindLong(3, chapter.toLong())
                                insertVerse.bindLong(4, verse.toLong())
                                insertVerse.bindString(5, text)
                                insertVerse.executeInsert()
                                count++
                            }
                        }
                    }
                }

                db.compileStatement(
                    "INSERT OR REPLACE INTO $TABLE_VERSIONS(version_code, name, verse_count, updated_at) VALUES (?, ?, ?, ?)"
                ).use { insertMeta ->
                    insertMeta.bindString(1, versionCode)
                    insertMeta.bindString(2, versionName)
                    insertMeta.bindLong(3, count.toLong())
                    insertMeta.bindLong(4, System.currentTimeMillis())
                    insertMeta.executeInsert()
                }
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun mergeVersionBooks(
        versionCode: String,
        versionName: String,
        books: BibleBookTextMap
    ) = synchronized(dbLock) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.compileStatement(
                "INSERT OR REPLACE INTO $TABLE_VERSES(version_code, book_number, chapter, verse, text) VALUES (?, ?, ?, ?, ?)"
            ).use { insertVerse ->
                books.forEach { (rawBook, chapters) ->
                    val bookNum = BibleCatalog.bookNumber(rawBook) ?: return@forEach
                    chapters.forEach { (chapter, verses) ->
                        verses.forEach { (verse, text) ->
                            if (chapter > 0 && verse > 0 && text.isNotBlank()) {
                                insertVerse.clearBindings()
                                insertVerse.bindString(1, versionCode)
                                insertVerse.bindLong(2, bookNum.toLong())
                                insertVerse.bindLong(3, chapter.toLong())
                                insertVerse.bindLong(4, verse.toLong())
                                insertVerse.bindString(5, text)
                                insertVerse.executeInsert()
                            }
                        }
                    }
                }
            }

            val totalCount = db.rawQuery(
                "SELECT COUNT(*) FROM $TABLE_VERSES WHERE version_code = ?",
                arrayOf(versionCode)
            ).use { cursor ->
                if (cursor.moveToFirst()) cursor.getInt(0) else 0
            }

            db.compileStatement(
                "INSERT OR REPLACE INTO $TABLE_VERSIONS(version_code, name, verse_count, updated_at) VALUES (?, ?, ?, ?)"
            ).use { insertMeta ->
                insertMeta.bindString(1, versionCode)
                insertMeta.bindString(2, versionName)
                insertMeta.bindLong(3, totalCount.toLong())
                insertMeta.bindLong(4, System.currentTimeMillis())
                insertMeta.executeInsert()
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun saveChapterVerses(
        versionCode: String,
        versionName: String,
        bookNumber: Int,
        chapter: Int,
        verses: Map<Int, String>
    ) = synchronized(dbLock) {
        if (bookNumber !in 1..66 || chapter <= 0 || verses.isEmpty()) return@synchronized
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.compileStatement(
                "INSERT OR REPLACE INTO $TABLE_VERSES(version_code, book_number, chapter, verse, text) VALUES (?, ?, ?, ?, ?)"
            ).use { insertVerse ->
                verses.forEach { (verse, text) ->
                    if (verse > 0 && text.isNotBlank()) {
                        insertVerse.clearBindings()
                        insertVerse.bindString(1, versionCode)
                        insertVerse.bindLong(2, bookNumber.toLong())
                        insertVerse.bindLong(3, chapter.toLong())
                        insertVerse.bindLong(4, verse.toLong())
                        insertVerse.bindString(5, text)
                        insertVerse.executeInsert()
                    }
                }
            }

            val totalCount = db.rawQuery(
                "SELECT COUNT(*) FROM $TABLE_VERSES WHERE version_code = ?",
                arrayOf(versionCode)
            ).use { cursor ->
                if (cursor.moveToFirst()) cursor.getInt(0) else verses.size
            }

            db.compileStatement(
                "INSERT OR REPLACE INTO $TABLE_VERSIONS(version_code, name, verse_count, updated_at) VALUES (?, ?, ?, ?)"
            ).use { insertMeta ->
                insertMeta.bindString(1, versionCode)
                insertMeta.bindString(2, versionName)
                insertMeta.bindLong(3, totalCount.toLong())
                insertMeta.bindLong(4, System.currentTimeMillis())
                insertMeta.executeInsert()
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun loadVersionMap(versionCode: String): BibleBookTextMap = synchronized(dbLock) {
        val db = readableDatabase
        val books = linkedMapOf<String, MutableMap<Int, MutableMap<Int, String>>>()
        db.rawQuery(
            """
            SELECT book_number, chapter, verse, text
            FROM $TABLE_VERSES
            WHERE version_code = ?
            ORDER BY book_number ASC, chapter ASC, verse ASC
            """.trimIndent(),
            arrayOf(versionCode)
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val bookNum = cursor.getInt(0)
                val chapter = cursor.getInt(1)
                val verse = cursor.getInt(2)
                val text = cursor.getString(3)
                val bookName = BibleCatalog.bookByNumber(bookNum)?.name ?: continue
                books
                    .getOrPut(bookName) { sortedMapOf() }
                    .getOrPut(chapter) { sortedMapOf() }[verse] = text
            }
        }
        books
    }

    fun loadAllVersions(): Map<String, BibleBookTextMap> = synchronized(dbLock) {
        val db = readableDatabase
        val all = linkedMapOf<String, MutableMap<String, MutableMap<Int, MutableMap<Int, String>>>>()
        db.rawQuery(
            """
            SELECT version_code, book_number, chapter, verse, text
            FROM $TABLE_VERSES
            ORDER BY version_code ASC, book_number ASC, chapter ASC, verse ASC
            """.trimIndent(),
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val code = cursor.getString(0)
                val bookNum = cursor.getInt(1)
                val chapter = cursor.getInt(2)
                val verse = cursor.getInt(3)
                val text = cursor.getString(4)
                val bookName = BibleCatalog.bookByNumber(bookNum)?.name ?: continue
                all
                    .getOrPut(code) { linkedMapOf() }
                    .getOrPut(bookName) { sortedMapOf() }
                    .getOrPut(chapter) { sortedMapOf() }[verse] = text
            }
        }
        all
    }

    fun deleteVersion(versionCode: String) = synchronized(dbLock) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABLE_VERSES, "version_code = ?", arrayOf(versionCode))
            db.delete(TABLE_VERSIONS, "version_code = ?", arrayOf(versionCode))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private companion object {
        const val DATABASE_NAME = "jasifa_biblia.db"
        const val DATABASE_VERSION = 1
        const val TABLE_VERSIONS = "bible_versions"
        const val TABLE_VERSES = "bible_verses"
    }
}
