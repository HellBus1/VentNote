package com.digiventure.ventnote.navigation

import androidx.navigation.NavGraph
import androidx.navigation.NavHostController
import androidx.navigation.NavOptionsBuilder
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class PageNavigationTest {

    @Test
    fun navigateToNotesPage_popsExistingBackStackEntryWithoutRecreating() {
        val navController: NavHostController = mock()
        whenever(navController.popBackStack(Route.NotesPage.routeName, false)).thenReturn(true)

        val navigation = PageNavigation(navController)
        navigation.navigateToNotesPage()

        verify(navController, times(1)).popBackStack(Route.NotesPage.routeName, false)
        verify(navController, never()).navigate(any<String>(), any<NavOptionsBuilder.() -> Unit>())
    }

    @Test
    fun navigateToNotesPage_fallsBackToNavigateWhenNotInBackStack() {
        val navController: NavHostController = mock()
        val graph: NavGraph = mock()
        whenever(navController.popBackStack(Route.NotesPage.routeName, false)).thenReturn(false)
        whenever(navController.graph).thenReturn(graph)

        val navigation = PageNavigation(navController)
        navigation.navigateToNotesPage()

        verify(navController, times(1)).popBackStack(Route.NotesPage.routeName, false)
        verify(navController, times(1)).navigate(
            eq(Route.NotesPage.routeName),
            any<NavOptionsBuilder.() -> Unit>()
        )
    }
}
