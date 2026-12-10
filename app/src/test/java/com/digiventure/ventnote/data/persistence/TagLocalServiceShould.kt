package com.digiventure.ventnote.data.persistence

import android.app.Application
import com.digiventure.utils.BaseUnitTest
import com.digiventure.ventnote.feature.widget.WidgetRefresher
import com.digiventure.ventnote.module.proxy.DatabaseProxy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class TagLocalServiceShould : BaseUnitTest() {
    private val app: Application = mock()
    private val proxy: DatabaseProxy = mock()
    private val tagDao: TagDAO = mock()
    private val refresher: WidgetRefresher = mock()

    private val sampleTag = TagModel(id = 1, name = "Work", colorHex = "#6650A4")
    private val sampleTags = listOf(sampleTag)

    private lateinit var service: TagLocalService

    @Before
    fun setup() {
        whenever(proxy.tagDao()).thenReturn(tagDao)
        service = TagLocalService(app, proxy, refresher)
    }

    @Test
    fun getAllTags_returnsTagListWithoutRefreshingWidgets() = runTest {
        whenever(tagDao.getAllTags()).thenReturn(flowOf(sampleTags))

        val result = service.getAllTags().first()

        assertEquals(Result.success(sampleTags), result)
        verify(refresher, never()).refresh(any())
    }

    @Test
    fun getAllTags_emitsFailureWhenDaoThrows() = runTest {
        whenever(tagDao.getAllTags()).thenReturn(flow { throw IllegalStateException("db error") })

        val result = service.getAllTags().first()

        assertTrue(result.isFailure)
        assertEquals("Failed to get tags", result.exceptionOrNull()?.message)
    }

    @Test
    fun insertTag_refreshesWidgetsOnSuccess() = runTest {
        whenever(tagDao.insertTag(sampleTag)).thenReturn(1L)

        val result = service.insertTag(sampleTag).first()

        assertEquals(Result.success(1L), result)
        verify(tagDao, times(1)).insertTag(sampleTag)
        verify(refresher, times(1)).refresh(app)
    }

    @Test
    fun insertTag_doesNotRefreshWidgetsOnFailure() = runTest {
        whenever(tagDao.insertTag(sampleTag)).thenThrow(RuntimeException("constraint"))

        val result = service.insertTag(sampleTag).first()

        assertTrue(result.isFailure)
        assertEquals("Failed to insert tag", result.exceptionOrNull()?.message)
        verify(refresher, never()).refresh(any())
    }

    @Test
    fun updateTag_refreshesWidgetsWhenRowUpdated() = runTest {
        whenever(tagDao.updateTag(sampleTag)).thenReturn(1)

        val result = service.updateTag(sampleTag).first()

        assertEquals(Result.success(true), result)
        verify(tagDao, times(1)).updateTag(sampleTag)
        verify(refresher, times(1)).refresh(app)
    }

    @Test
    fun updateTag_doesNotRefreshWidgetsOnFailure() = runTest {
        whenever(tagDao.updateTag(sampleTag)).thenThrow(RuntimeException("io"))

        val result = service.updateTag(sampleTag).first()

        assertTrue(result.isFailure)
        assertEquals("Failed to update tag", result.exceptionOrNull()?.message)
        verify(refresher, never()).refresh(any())
    }

    @Test
    fun deleteTag_refreshesWidgetsWhenRowDeleted() = runTest {
        whenever(tagDao.deleteTag(sampleTag)).thenReturn(1)

        val result = service.deleteTag(sampleTag).first()

        assertEquals(Result.success(true), result)
        verify(tagDao, times(1)).deleteTag(sampleTag)
        verify(refresher, times(1)).refresh(app)
    }

    @Test
    fun deleteTag_doesNotRefreshWidgetsOnFailure() = runTest {
        whenever(tagDao.deleteTag(sampleTag)).thenThrow(RuntimeException("io"))

        val result = service.deleteTag(sampleTag).first()

        assertTrue(result.isFailure)
        assertEquals("Failed to delete tag", result.exceptionOrNull()?.message)
        verify(refresher, never()).refresh(any())
    }

    @Test
    fun getTagsForNote_returnsTagsWithoutRefreshingWidgets() = runTest {
        whenever(tagDao.getTagsForNote(42)).thenReturn(sampleTags)

        val result = service.getTagsForNote(42).first()

        assertEquals(Result.success(sampleTags), result)
        verify(refresher, never()).refresh(any())
    }

    @Test
    fun setTagsForNote_refreshesWidgetsOnSuccess() = runTest {
        whenever(tagDao.setTagsForNote(42, listOf(1, 2))).then { Unit }

        val result = service.setTagsForNote(42, listOf(1, 2)).first()

        assertEquals(Result.success(true), result)
        verify(tagDao, times(1)).setTagsForNote(42, listOf(1, 2))
        verify(refresher, times(1)).refresh(app)
    }

    @Test
    fun setTagsForNote_doesNotRefreshWidgetsOnFailure() = runTest {
        whenever(tagDao.setTagsForNote(42, listOf(1, 2))).thenThrow(RuntimeException("tx fail"))

        val result = service.setTagsForNote(42, listOf(1, 2)).first()

        assertTrue(result.isFailure)
        assertEquals("Failed to set tags for note", result.exceptionOrNull()?.message)
        verify(refresher, never()).refresh(any())
    }
}
