package com.digiventure.ventnote.data.google_drive

import android.app.Application
import com.digiventure.ventnote.data.persistence.NoteModel
import com.digiventure.ventnote.data.persistence.NoteTagCrossRef
import com.digiventure.ventnote.data.persistence.TagModel
import com.digiventure.ventnote.feature.widget.WidgetRefresher
import com.digiventure.ventnote.module.proxy.DatabaseProxy
import com.google.api.client.http.ByteArrayContent
import com.google.api.services.drive.Drive
import com.google.api.services.drive.model.File
import com.google.api.services.drive.model.FileList
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.nio.charset.StandardCharsets
import java.util.Date
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GoogleDriveService @Inject constructor(
    private val app: Application,
    private val proxy: DatabaseProxy,
    private val refresher: WidgetRefresher
) {
    companion object {
        private const val FILE_MIME_TYPE = "application/json"
        private const val APP_DATA_FOLDER_SPACE = "appDataFolder"
        internal const val MAX_BACKUP_SIZE_BYTES = 10 * 1024 * 1024 // 10 MB hard cap
        private const val DEFAULT_TAG_COLOR_HEX = "#90CAF9"
        private val HEX_COLOR_REGEX = Regex("^#([0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})$")

        fun createBackupGson(): Gson {
            return GsonBuilder()
                .registerTypeAdapter(Date::class.java, DateTypeAdapter())
                .create()
        }
    }

    private val gson: Gson = createBackupGson()

    /**
     * Uploads the full database as a [BackupPayload] JSON to Google Drive.
     *
     * @param payload The complete backup payload (notes + tags + noteTags).
     * @param fileName The name of the file to be uploaded.
     * @param drive The Google Drive instance.
     */
    suspend fun uploadDatabaseFile(payload: BackupPayload, fileName: String, drive: Drive?): Result<File?> =
        withContext(Dispatchers.IO) {
            return@withContext try {
                val safeFileName = fileName.replace("/", "_").replace("\\", "_")
                val metaData = getMetaData(safeFileName)
                metaData.parents = listOf(APP_DATA_FOLDER_SPACE)
                val jsonString = gson.toJson(payload)
                val fileContent = ByteArrayContent(FILE_MIME_TYPE, jsonString.toByteArray(StandardCharsets.UTF_8))
                val result = drive?.files()?.create(metaData, fileContent)?.execute()
                Result.success(result)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /**
     * Reads a JSON file from Google Drive and restores its contents to the database.
     *
     * Supports two formats:
     * 1. **New format** (version 1+): `{"version":1,"notes":[...],"tags":[...],"noteTags":[...]}`
     * 2. **Legacy format** (version 0): a plain JSON array `[{note},{note},...]`
     *
     * Inspects the JSON structure (object vs array) rather than speculative deserialization
     * to prevent misleading errors, enforces a bounded stream size limit, and sanitizes
     * deserialized records against reflection-injected nulls.
     */
    suspend fun readFile(fileId: String, drive: Drive?): Result<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            val jsonString = drive?.files()?.get(fileId)?.executeMediaAsInputStream()?.use { stream ->
                readBoundedUtf8(stream, MAX_BACKUP_SIZE_BYTES)
            } ?: return@withContext Result.failure(Exception("Empty file"))

            val jsonElement = try {
                JsonParser.parseString(jsonString)
            } catch (e: Exception) {
                return@withContext Result.failure(Exception("Invalid JSON backup: ${e.message}", e))
            }

            if (jsonElement.isJsonObject) {
                // New format — restore notes, tags, and note-tag cross refs
                val payload = gson.fromJson(jsonElement.asJsonObject, BackupPayload::class.java)
                val notes = (payload?.notes ?: emptyList()).mapNotNull { sanitizeNote(it) }
                val tags = (payload?.tags ?: emptyList()).mapNotNull { sanitizeTag(it) }
                val noteTags = payload?.noteTags ?: emptyList()

                proxy.dao().upsertNotes(notes)
                if (tags.isNotEmpty()) {
                    upsertTags(tags)
                }
                if (noteTags.isNotEmpty()) {
                    val allNoteIds = (notes.map { it.id } + proxy.dao().getSyncNotes().map { it.id }).toSet()
                    val allTagIds = (tags.map { it.id } + proxy.tagDao().getAllTagsSync().map { it.id }).toSet()
                    val validCrossRefs = noteTags.filter { it.noteId in allNoteIds && it.tagId in allTagIds }
                    if (validCrossRefs.isNotEmpty()) {
                        upsertNoteTagCrossRefs(validCrossRefs)
                    }
                }
            } else if (jsonElement.isJsonArray) {
                // Legacy format — plain array of NoteModel
                val notes = (gson.fromJson(jsonElement.asJsonArray, Array<NoteModel>::class.java)?.toList() ?: emptyList())
                    .mapNotNull { sanitizeNote(it) }
                proxy.dao().upsertNotes(notes)
                // Tags remain empty — notes become "uncategorized"
            } else {
                return@withContext Result.failure(Exception("Unexpected backup file format: expected JSON object or array"))
            }

            // Refresh widget after restore
            refresher.refresh(app)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun readBoundedUtf8(inputStream: InputStream, maxBytes: Int): String {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        var totalBytes = 0
        while (true) {
            val bytesRead = inputStream.read(buffer)
            if (bytesRead == -1) break
            totalBytes += bytesRead
            if (totalBytes > maxBytes) {
                throw IllegalArgumentException("Backup file exceeds maximum allowed size (${maxBytes / (1024 * 1024)} MB)")
            }
            output.write(buffer, 0, bytesRead)
        }
        return output.toString(StandardCharsets.UTF_8.name())
    }

    @Suppress("SENSELESS_COMPARISON")
    private fun sanitizeNote(raw: NoteModel?): NoteModel? {
        if (raw == null) return null
        val now = Date(System.currentTimeMillis())
        return NoteModel(
            id = raw.id,
            title = if (raw.title != null) raw.title else "",
            note = if (raw.note != null) raw.note else "",
            createdAt = if (raw.createdAt != null) raw.createdAt else now,
            updatedAt = if (raw.updatedAt != null) raw.updatedAt else now,
            isPinned = raw.isPinned
        )
    }

    @Suppress("SENSELESS_COMPARISON")
    private fun sanitizeTag(raw: TagModel?): TagModel? {
        if (raw == null) return null
        val cleanName = (if (raw.name != null) raw.name else "").trim()
        if (cleanName.isEmpty()) return null
        val rawColor = if (raw.colorHex != null) raw.colorHex.trim() else ""
        val cleanColor = if (HEX_COLOR_REGEX.matches(rawColor)) rawColor else DEFAULT_TAG_COLOR_HEX
        return TagModel(
            id = raw.id,
            name = cleanName,
            colorHex = cleanColor
        )
    }

    /**
     * Queries files from Google Drive within the appDataFolder.
     */
    suspend fun queryFiles(drive: Drive?): Result<FileList?> = withContext(Dispatchers.IO) {
        return@withContext try {
            val fileList = drive?.files()?.list()?.setSpaces(APP_DATA_FOLDER_SPACE)?.execute()
            Result.success(fileList)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Deletes a file from Google Drive.
     */
    suspend fun deleteFile(fileId: String, drive: Drive?): Result<Void?> = withContext(Dispatchers.IO) {
        return@withContext try {
            val result = drive?.files()?.delete(fileId)?.execute()
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun getMetaData(fileName: String): File {
        return File().setMimeType(FILE_MIME_TYPE).setName(fileName)
    }

    private suspend fun upsertTags(tags: List<TagModel>) {
        proxy.tagDao().upsertTags(tags)
    }

    private suspend fun upsertNoteTagCrossRefs(crossRefs: List<NoteTagCrossRef>) {
        proxy.tagDao().upsertNoteTagCrossRefs(crossRefs)
    }
}