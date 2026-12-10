package com.digiventure.ventnote.feature.widget

import android.content.Context
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

interface WidgetRefresher {
    fun refresh(context: Context)
}

class NoteWidgetRefresher(
    private val coroutineScope: CoroutineScope,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val updateNotesListWidgets: suspend (Context) -> Unit = { ctx ->
        NoteWidgetProvider.updateAllWidgets(ctx)
    }
) : WidgetRefresher {

    @Inject
    constructor(coroutineScope: CoroutineScope) : this(
        coroutineScope = coroutineScope,
        ioDispatcher = Dispatchers.IO,
        updateNotesListWidgets = { ctx -> NoteWidgetProvider.updateAllWidgets(ctx) }
    )

    override fun refresh(context: Context) {
        val appContext = context.applicationContext ?: context
        coroutineScope.launch(ioDispatcher) {
            runCatching { updateNotesListWidgets(appContext) }
        }
    }
}
