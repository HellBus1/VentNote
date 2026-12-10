package com.digiventure.ventnote.navigation

import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.digiventure.ventnote.data.persistence.NoteModel
import com.digiventure.ventnote.feature.backup.BackupPage
import com.digiventure.ventnote.feature.note_creation.NoteCreationPage
import com.digiventure.ventnote.feature.note_detail.NoteDetailPage
import com.digiventure.ventnote.feature.notes.NotesPage
import com.digiventure.ventnote.feature.share_preview.SharePreviewPage
import com.digiventure.ventnote.feature.tag_manager.TagManagerPage

@Composable
fun NavGraph(navHostController: NavHostController, openDrawer: () -> Unit) {
    val emptyString = ""
    val noteIdNavArgument = "noteId"
    val noteDataNavArgument = "noteData"
    val stringZero = "0"

    NavHost(
        navController = navHostController,
        startDestination = Route.NotesPage.routeName,
        enterTransition = {
            fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)) +
                slideInHorizontally(animationSpec = tween(240, easing = FastOutSlowInEasing)) { it / 12 }
        },
        exitTransition = {
            fadeOut(animationSpec = tween(240, easing = FastOutSlowInEasing), targetAlpha = 0.92f) +
                slideOutHorizontally(animationSpec = tween(240, easing = FastOutSlowInEasing)) { -it / 16 }
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing), initialAlpha = 0.92f) +
                slideInHorizontally(animationSpec = tween(220, easing = FastOutSlowInEasing)) { -it / 16 }
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(200, easing = FastOutSlowInEasing)) +
                slideOutHorizontally(animationSpec = tween(220, easing = FastOutSlowInEasing)) { it / 12 }
        }
    ) {
        composable(Route.NotesPage.routeName) {
            NotesPage(navHostController = navHostController, openDrawer = openDrawer)
        }
        composable(
            route = "${Route.NoteDetailPage.routeName}/{${noteIdNavArgument}}",
            arguments = listOf(navArgument(noteIdNavArgument) {
                type = NavType.StringType
                defaultValue = emptyString
            })
        ) {
            NoteDetailPage(
                navHostController = navHostController,
                id = it.arguments?.getString(noteIdNavArgument) ?: stringZero
            )
        }
        composable(Route.NoteCreationPage.routeName) {
            NoteCreationPage(navHostController = navHostController)
        }
        composable(
            route = "${Route.SharePreviewPage.routeName}/{${noteDataNavArgument}}",
            arguments = listOf(navArgument(noteDataNavArgument) {
                type = NoteModelParamType()
            })
        ) {
            val note = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                it.arguments?.getParcelable(noteDataNavArgument, NoteModel::class.java)
            } else {
                @Suppress("DEPRECATION")
                it.arguments?.getParcelable(noteDataNavArgument)
            }
            SharePreviewPage(navHostController = navHostController, note = note)
        }
        composable(Route.BackupPage.routeName) {
            BackupPage(navHostController = navHostController)
        }
        composable(Route.TagManagerPage.routeName) {
            TagManagerPage(navHostController = navHostController)
        }
    }
}
