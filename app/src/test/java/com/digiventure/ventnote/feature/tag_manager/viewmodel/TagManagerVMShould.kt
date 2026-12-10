package com.digiventure.ventnote.feature.tag_manager.viewmodel

import com.digiventure.utils.BaseUnitTest
import com.digiventure.utils.getValueForTest
import com.digiventure.ventnote.data.persistence.TagModel
import com.digiventure.ventnote.data.persistence.TagRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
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
}
