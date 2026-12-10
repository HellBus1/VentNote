package com.digiventure.ventnote.feature.widget

import android.content.Context
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class NoteWidgetRefresherTest {

    private val context: Context = mock()

    @Test
    fun refresh_updatesNotesListWidgets() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val scope = TestScope(dispatcher)
        var listUpdates = 0

        val refresher = NoteWidgetRefresher(
            coroutineScope = scope,
            ioDispatcher = dispatcher,
            updateNotesListWidgets = { listUpdates++ }
        )

        refresher.refresh(context)
        scope.advanceUntilIdle()

        assertEquals(1, listUpdates)
    }

    @Test
    fun refresh_usesApplicationContextWhenAvailable() = runTest {
        val appContext: Context = mock()
        whenever(context.applicationContext).thenReturn(appContext)
        val dispatcher = StandardTestDispatcher(testScheduler)
        val scope = TestScope(dispatcher)
        var receivedContext: Context? = null

        val refresher = NoteWidgetRefresher(
            coroutineScope = scope,
            ioDispatcher = dispatcher,
            updateNotesListWidgets = { ctx -> receivedContext = ctx }
        )

        refresher.refresh(context)
        scope.advanceUntilIdle()

        assertSame(appContext, receivedContext)
    }

    @Test
    fun refresh_fallsBackToContextWhenApplicationContextIsNull() = runTest {
        whenever(context.applicationContext).thenReturn(null)
        val dispatcher = StandardTestDispatcher(testScheduler)
        val scope = TestScope(dispatcher)
        var receivedContext: Context? = null

        val refresher = NoteWidgetRefresher(
            coroutineScope = scope,
            ioDispatcher = dispatcher,
            updateNotesListWidgets = { ctx -> receivedContext = ctx }
        )

        refresher.refresh(context)
        scope.advanceUntilIdle()

        assertSame(context, receivedContext)
    }

    @Test
    fun refresh_whenUpdaterThrows_swallowsExceptionSafely() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val scope = TestScope(dispatcher)

        val refresher = NoteWidgetRefresher(
            coroutineScope = scope,
            ioDispatcher = dispatcher,
            updateNotesListWidgets = { throw IllegalStateException("Widget host unavailable") }
        )

        refresher.refresh(context)
        scope.advanceUntilIdle()
    }
}
