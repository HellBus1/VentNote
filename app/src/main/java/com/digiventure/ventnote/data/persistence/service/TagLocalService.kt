package com.digiventure.ventnote.data.persistence

import android.app.Application
import com.digiventure.ventnote.feature.widget.WidgetRefresher
import com.digiventure.ventnote.module.proxy.DatabaseProxy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

class TagLocalService @Inject constructor(
    private val app: Application,
    private val proxy: DatabaseProxy,
    private val refresher: WidgetRefresher
) {
    fun getAllTags(): Flow<Result<List<TagModel>>> {
        return proxy.tagDao().getAllTags().map {
            Result.success(it)
        }.catch {
            emit(Result.failure(RuntimeException("Failed to get tags")))
        }
    }

    fun insertTag(tag: TagModel): Flow<Result<Long>> = flow {
        val result = proxy.tagDao().insertTag(tag)
        emit(Result.success(result))
    }.onEach {
        if (it.isSuccess) refresher.refresh(app)
    }.catch {
        emit(Result.failure(RuntimeException("Failed to insert tag")))
    }

    fun updateTag(tag: TagModel): Flow<Result<Boolean>> = flow {
        val result = proxy.tagDao().updateTag(tag) >= 1
        emit(Result.success(result))
    }.onEach {
        if (it.isSuccess) refresher.refresh(app)
    }.catch {
        emit(Result.failure(RuntimeException("Failed to update tag")))
    }

    fun deleteTag(tag: TagModel): Flow<Result<Boolean>> = flow {
        val result = proxy.tagDao().deleteTag(tag) >= 1
        emit(Result.success(result))
    }.onEach {
        if (it.isSuccess) refresher.refresh(app)
    }.catch {
        emit(Result.failure(RuntimeException("Failed to delete tag")))
    }

    fun getTagsForNote(noteId: Int): Flow<Result<List<TagModel>>> = flow {
        val result = proxy.tagDao().getTagsForNote(noteId)
        emit(Result.success(result))
    }.catch {
        emit(Result.failure(RuntimeException("Failed to get tags for note")))
    }

    fun setTagsForNote(noteId: Int, tagIds: List<Int>): Flow<Result<Boolean>> = flow {
        proxy.tagDao().setTagsForNote(noteId, tagIds)
        emit(Result.success(true))
    }.onEach {
        if (it.isSuccess) refresher.refresh(app)
    }.catch {
        emit(Result.failure(RuntimeException("Failed to set tags for note")))
    }
}
