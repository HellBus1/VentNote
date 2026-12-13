package com.digiventure.ventnote.feature.backup.viewmodel

import android.app.Application
import android.util.Log
import com.digiventure.ventnote.BuildConfig
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.digiventure.ventnote.commons.Constants
import com.digiventure.ventnote.config.DriveAPI
import com.digiventure.ventnote.data.google_drive.BackupPayload
import com.digiventure.ventnote.data.google_drive.GoogleDriveRepository
import com.digiventure.ventnote.data.persistence.NoteRepository
import com.digiventure.ventnote.data.persistence.TagRepository
import com.digiventure.ventnote.module.proxy.DatabaseProxy
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.api.services.drive.Drive
import com.google.api.services.drive.model.File
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
open class BackupPageVM @Inject constructor(
    private val app: Application,
    private val repository: GoogleDriveRepository,
    private val databaseRepository: NoteRepository,
    private val tagRepository: TagRepository,
    private val databaseProxy: DatabaseProxy
): ViewModel(), BackupPageBaseVM {
    private val _uiState = mutableStateOf(BackupPageState())
    override val uiState: State<BackupPageState> = _uiState

    private val _driveBackupFileList = MutableLiveData<List<File>>()
    override val driveBackupFileList: LiveData<List<File>> = _driveBackupFileList

    override fun backupDatabase() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(fileBackupState = FileBackupState.SyncStarted)

            try {
                val drive = getDriveInstance()
                val notesResult = databaseRepository.getNoteList(Constants.UPDATED_AT, Constants.DESCENDING).first()
                val notes = notesResult.getOrDefault(listOf())
                val tags = tagRepository.getAllTags().first().getOrDefault(emptyList())
                val noteTags = databaseProxy.tagDao().getAllNoteTagCrossRefs()
                val payload = BackupPayload(
                    version = 1,
                    notes = notes,
                    tags = tags,
                    noteTags = noteTags
                )
                repository.uploadDatabaseFile(
                    payload,
                    getDatabaseNameWithTimestamps(),
                    drive
                ).onEach { result ->
                    if (result.isSuccess) {
                        // Clean up old backups first (seamlessly)
                        cleanupOldBackups(drive)

                        // Then update UI state and fetch final list
                        _uiState.value = _uiState.value.copy(fileBackupState = FileBackupState.SyncFinished)
                        getBackupFileList()
                    } else {
                        val errorMessage = result.exceptionOrNull()?.message ?: Constants.EMPTY_STRING
                        _uiState.value = _uiState.value.copy(fileBackupState = FileBackupState.SyncFailed(errorMessage))
                    }
                }.first()
            } catch (e: Exception) {
                val errorMessage = e.message ?: Constants.EMPTY_STRING
                _uiState.value = _uiState.value.copy(fileBackupState = FileBackupState.SyncFailed(errorMessage))
            }
        }
    }

    override fun restoreDatabase(fileId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(fileRestoreState = FileRestoreState.SyncStarted)

            try {
                val drive = getDriveInstance()
                repository.restoreDatabaseFile(fileId, drive)
                    .onEach { result ->
                        result.fold(
                            onSuccess = {
                                _uiState.value = _uiState.value.copy(fileRestoreState = FileRestoreState.SyncFinished)
                            },
                            onFailure = { e ->
                                val errorMessage = e.message ?: Constants.EMPTY_STRING
                                _uiState.value = _uiState.value.copy(fileRestoreState = FileRestoreState.SyncFailed(errorMessage))
                            }
                        )
                    }.last()
            } catch (e: Exception) {
                val errorMessage = e.message ?: Constants.EMPTY_STRING
                _uiState.value = _uiState.value.copy(fileRestoreState = FileRestoreState.SyncFailed(errorMessage))
            }
        }
    }

    override fun getBackupFileList() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(listOfBackupFileState = FileBackupListState.FileBackupListStarted)

            try {
                val drive = getDriveInstance()
                repository.getBackupFileList(drive).collect { result ->
                    if (result.isSuccess) {
                        val files = result.getOrNull()
                        _driveBackupFileList.value = files ?: emptyList()
                        _uiState.value = _uiState.value.copy(listOfBackupFileState = FileBackupListState.FileBackupListFinished)
                    } else {
                        val errorMessage = result.exceptionOrNull()?.message ?: Constants.EMPTY_STRING
                        _uiState.value = _uiState.value.copy(
                            listOfBackupFileState = FileBackupListState.FileBackupListFailed(
                                errorMessage
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                val errorMessage = e.message ?: Constants.EMPTY_STRING
                _uiState.value = _uiState.value.copy(
                    listOfBackupFileState = FileBackupListState.FileBackupListFailed(
                        errorMessage
                    )
                )
            }
        }
    }

    override fun deleteDatabase(fileId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(fileDeleteState = FileDeleteState.SyncStarted)

            try {
                val drive = getDriveInstance()
                repository.deleteFile(fileId, drive)
                    .onEach { result ->
                        if (result.isSuccess) {
                            // Optimistically remove from local list for instant seamless UI update
                            _driveBackupFileList.value = _driveBackupFileList.value?.filter { it.id != fileId } ?: emptyList()
                            _uiState.value = _uiState.value.copy(fileDeleteState = FileDeleteState.SyncFinished)
                            getBackupFileList()
                        } else {
                            val errorMessage = result.exceptionOrNull()?.message ?: Constants.EMPTY_STRING
                            _uiState.value = _uiState.value.copy(fileDeleteState = FileDeleteState.SyncFailed(errorMessage))
                        }
                    }.last()
            } catch (e: Exception) {
                val errorMessage = e.message ?: Constants.EMPTY_STRING
                _uiState.value = _uiState.value.copy(fileDeleteState = FileDeleteState.SyncFailed(errorMessage))
            }
        }
    }

    override fun clearBackupFileList() {
        _driveBackupFileList.value = emptyList()
        _uiState.value = _uiState.value.copy(
            listOfBackupFileState = FileBackupListState.FileBackupListFinished,
            fileBackupState = FileBackupState.SyncInitial,
            fileRestoreState = FileRestoreState.SyncInitial,
            fileDeleteState = FileDeleteState.SyncInitial
        )
    }

    open fun getDriveInstance(): Drive? {
        return GoogleSignIn.getLastSignedInAccount(app.applicationContext)?.run {
            DriveAPI.getInstance(app.applicationContext, this)
        }
    }

    sealed class FileBackupState {
        data object SyncInitial : FileBackupState()
        data object SyncStarted : FileBackupState()
        data object SyncFinished : FileBackupState()
        data class SyncFailed(val errorMessage: String) : FileBackupState()
    }

    sealed class FileRestoreState {
        data object SyncInitial : FileRestoreState()
        data object SyncStarted : FileRestoreState()
        data object SyncFinished : FileRestoreState()
        data class SyncFailed(val errorMessage: String) : FileRestoreState()
    }

    sealed class FileDeleteState {
        data object SyncInitial : FileDeleteState()
        data object SyncStarted : FileDeleteState()
        data object SyncFinished : FileDeleteState()
        data class SyncFailed(val errorMessage: String) : FileDeleteState()
    }

    sealed class FileBackupListState {
        data object FileBackupListStarted : FileBackupListState()
        data object FileBackupListFinished : FileBackupListState()
        data class FileBackupListFailed(val errorMessage: String) : FileBackupListState()
    }

    data class BackupPageState(
        var listOfBackupFileState: FileBackupListState = FileBackupListState.FileBackupListFinished,
        var fileBackupState: FileBackupState = FileBackupState.SyncInitial,
        var fileRestoreState: FileRestoreState = FileRestoreState.SyncInitial,
        var fileDeleteState: FileDeleteState = FileDeleteState.SyncInitial
    )

    private fun getDatabaseNameWithTimestamps(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val timestamp = dateFormat.format(Calendar.getInstance().time)
        val jsonFormat = ".json"
        return Constants.BACKUP_FILE_NAME + "_" + timestamp + jsonFormat
    }

    /**
     * Cleans up old backup files, keeping only the last 10 most recent backups.
     * This prevents unlimited growth of backup files in Google Drive.
     */
    private suspend fun cleanupOldBackups(drive: Drive?) {
        try {
            // Fetch latest list directly to determine what to delete
            // This runs in the background within the existing scope
            repository.getBackupFileList(drive).collect { result ->
                if (result.isSuccess) {
                    val backupFiles = result.getOrNull() ?: emptyList()

                    // Keep only last 10 backups
                    val maxBackups = 10

                    if (backupFiles.size > maxBackups) {
                        // Sort by creation time (newest first)
                        val sortedFiles = backupFiles.sortedByDescending { it.createdTime?.value ?: 0L }

                        // Get files to delete (all except the first 10)
                        val filesToDelete = sortedFiles.drop(maxBackups)
                        
                        // Delete old backup files
                        filesToDelete.forEach { file ->
                            repository.deleteFile(file.id, drive).last()
                        }
                    }
                }
            }
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) {
                Log.e("BackupPageVM", "Cleanup failed: ${e.message}")
            }
        }
    }
}