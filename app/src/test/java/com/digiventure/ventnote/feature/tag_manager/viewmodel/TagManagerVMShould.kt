package com.digiventure.ventnote.feature.tag_manager.viewmodel

import com.digiventure.utils.BaseUnitTest
import com.digiventure.utils.getValueForTest
import com.digiventure.ventnote.data.persistence.TagModel
import com.digiventure.ventnote.data.persistence.TagRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class TagManagerVMShould : BaseUnitTest() {

    private val tagRepository: TagRepository = mock()

    @Test
    fun observeTags_whenAlreadyActive_doesNotStackDuplicateCollectors() = runTest {
        val tags = listOf(TagModel(1, "Work", "#90CAF9"))
        val tagsFlow = MutableStateFlow(Result.success(tags))
        whenever(tagRepository.getAllTags()).thenReturn(tagsFlow)

        val viewModel = TagManagerVM(tagRepository)
        viewModel.observeTags()
        viewModel.observeTags()

        verify(tagRepository, times(1)).getAllTags()
        assertEquals(Result.success(tags), viewModel.tagList.getValueForTest())
    }

    @Test
    fun insertTag_succeedsWhenNameIsUnique() = runTest {
        val existing = listOf(TagModel(1, "Work", "#90CAF9"))
        val newTag = TagModel(0, "Personal", "#A5D6A7")
        whenever(tagRepository.getAllTags()).thenReturn(flowOf(Result.success(existing)))
        whenever(tagRepository.insertTag(newTag)).thenReturn(flowOf(Result.success(2L)))

        val viewModel = TagManagerVM(tagRepository)
        val result = viewModel.insertTag(newTag)

        assertTrue(result.isSuccess)
        assertEquals(2L, result.getOrNull())
        verify(tagRepository, times(1)).insertTag(newTag)
    }

    @Test
    fun insertTag_failsWhenDuplicateNameExistsIgnoringCaseAndWhitespace() = runTest {
        val existing = listOf(TagModel(1, "Work", "#90CAF9"))
        val duplicateTag = TagModel(0, "  work  ", "#EF5350")
        whenever(tagRepository.getAllTags()).thenReturn(flowOf(Result.success(existing)))

        val viewModel = TagManagerVM(tagRepository)
        val result = viewModel.insertTag(duplicateTag)

        assertTrue(result.isFailure)
        assertEquals("Tag name already exists", result.exceptionOrNull()?.message)
        verify(tagRepository, never()).insertTag(any())
    }

    @Test
    fun updateTag_succeedsWhenUpdatingSameTag() = runTest {
        val existing = listOf(TagModel(1, "Work", "#90CAF9"))
        val updatedTag = TagModel(1, "Work", "#EF5350")
        whenever(tagRepository.getAllTags()).thenReturn(flowOf(Result.success(existing)))
        whenever(tagRepository.updateTag(updatedTag)).thenReturn(flowOf(Result.success(true)))

        val viewModel = TagManagerVM(tagRepository)
        val result = viewModel.updateTag(updatedTag)

        assertTrue(result.isSuccess)
        assertEquals(true, result.getOrNull())
        verify(tagRepository, times(1)).updateTag(updatedTag)
    }

    @Test
    fun updateTag_failsWhenRenamingToAnotherExistingTag() = runTest {
        val existing = listOf(
            TagModel(1, "Work", "#90CAF9"),
            TagModel(2, "Personal", "#A5D6A7")
        )
        val conflictingUpdate = TagModel(2, "WORK", "#EF5350")
        whenever(tagRepository.getAllTags()).thenReturn(flowOf(Result.success(existing)))

        val viewModel = TagManagerVM(tagRepository)
        val result = viewModel.updateTag(conflictingUpdate)

        assertTrue(result.isFailure)
        assertEquals("Tag name already exists", result.exceptionOrNull()?.message)
        verify(tagRepository, never()).updateTag(any())
    }

    @Test
    fun deleteTag_delegatesToRepositoryAndReturnsSuccess() = runTest {
        val tag = TagModel(1, "Work", "#90CAF9")
        whenever(tagRepository.deleteTag(tag)).thenReturn(flowOf(Result.success(true)))

        val viewModel = TagManagerVM(tagRepository)
        val result = viewModel.deleteTag(tag)

        assertTrue(result.isSuccess)
        assertEquals(true, result.getOrNull())
        verify(tagRepository, times(1)).deleteTag(tag)
    }

    @Test
    fun deleteTag_returnsFailureWhenRepositoryThrows() = runTest {
        val tag = TagModel(1, "Work", "#90CAF9")
        val error = RuntimeException("Delete failed")
        whenever(tagRepository.deleteTag(tag)).thenThrow(error)

        val viewModel = TagManagerVM(tagRepository)
        val result = viewModel.deleteTag(tag)

        assertTrue(result.isFailure)
        assertEquals(error, result.exceptionOrNull())
    }
}
