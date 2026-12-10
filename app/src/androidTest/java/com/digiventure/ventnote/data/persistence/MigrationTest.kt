package com.digiventure.ventnote.data.persistence

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.digiventure.ventnote.config.NoteDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    private val TEST_DB = "migration-test"

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        NoteDatabase::class.java.canonicalName,
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    @Throws(IOException::class)
    fun migrate1To2() {
        var db = helper.createDatabase(TEST_DB, 1)

        // db has schema version 1. insert some data using SQL queries.
        // You cannot use DAO classes because they expect the latest schema.
        db.execSQL("INSERT INTO note_table (title, note, created_at, updated_at) VALUES ('Title 1', 'Note 1', 123456789, 123456789)")

        // Prepare for the next version.
        db.close()

        // Re-open the database with version 2 and provide the manual migration.
        db = helper.runMigrationsAndValidate(TEST_DB, 2, true, NoteDatabase.MIGRATION_1_2)
        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate2To3() {
        var db = helper.createDatabase(TEST_DB, 2)

        // db has schema version 2. insert some data.
        db.execSQL("INSERT INTO note_table (title, note, created_at, updated_at) VALUES ('Title 2', 'Note 2', 987654321, 987654321)")

        db.close()

        // Re-open with version 3 and provide the manual migration.
        db = helper.runMigrationsAndValidate(TEST_DB, 3, true, NoteDatabase.MIGRATION_2_3)
        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate3To4() {
        var db = helper.createDatabase(TEST_DB, 3)
        db.execSQL("INSERT INTO note_table (id, title, note, created_at, updated_at) VALUES (1, 'Title 3', 'Note 3', 1000, 1000)")
        db.close()

        db = helper.runMigrationsAndValidate(TEST_DB, 4, true, NoteDatabase.MIGRATION_3_4)
        db.execSQL("INSERT INTO tag_table (id, name, color_hex) VALUES (10, 'Work', '#6650A4')")
        db.execSQL("INSERT INTO note_tag_table (noteId, tagId) VALUES (1, 10)")

        db.query("SELECT tagId FROM note_tag_table WHERE noteId = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(10, cursor.getInt(0))
        }
        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate4To5() {
        var db = helper.createDatabase(TEST_DB, 4)
        db.execSQL("INSERT INTO note_table (id, title, note, created_at, updated_at) VALUES (1, 'Title 4', 'Note 4', 2000, 2000)")
        db.close()

        db = helper.runMigrationsAndValidate(TEST_DB, 5, true, NoteDatabase.MIGRATION_4_5)

        db.query("SELECT title, is_pinned FROM note_table WHERE id = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Title 4", cursor.getString(0))
            assertEquals(0, cursor.getInt(1))
        }
        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun migrateAll1To5() {
        var db = helper.createDatabase(TEST_DB, 1)
        db.execSQL("INSERT INTO note_table (id, title, note, created_at, updated_at) VALUES (1, 'Legacy', 'Body', 111, 222)")
        db.close()

        db = helper.runMigrationsAndValidate(
            TEST_DB,
            5,
            true,
            NoteDatabase.MIGRATION_1_2,
            NoteDatabase.MIGRATION_2_3,
            NoteDatabase.MIGRATION_3_4,
            NoteDatabase.MIGRATION_4_5
        )

        db.query("SELECT title, note, is_pinned FROM note_table WHERE id = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Legacy", cursor.getString(0))
            assertEquals("Body", cursor.getString(1))
            assertEquals(0, cursor.getInt(2))
        }
        db.close()
    }
}
