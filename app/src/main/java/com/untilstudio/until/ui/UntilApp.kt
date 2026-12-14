package com.untilstudio.until.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.untilstudio.until.data.AppRepository
import com.untilstudio.until.domain.sortForDisplay
import com.untilstudio.until.ui.theme.LocalUntilColors

private sealed interface Screen {
    data object Home : Screen
    data class Detail(val id: String) : Screen
    data class Edit(val id: String?) : Screen
    data object Privacy : Screen
}

private val Screen.depth: Int
    get() = when (this) {
        Screen.Home -> 0
        is Screen.Detail -> 1
        is Screen.Edit -> 2
        Screen.Privacy -> 1
    }

private val Screen.saveKey: String
    get() = when (this) {
        Screen.Home -> "home"
        is Screen.Detail -> "detail:$id"
        is Screen.Edit -> "edit:${id.orEmpty()}"
        Screen.Privacy -> "privacy"
    }

private fun screenFromKey(key: String): Screen = when {
    key == "home" -> Screen.Home
    key.startsWith("detail:") -> Screen.Detail(key.removePrefix("detail:"))
    key.startsWith("edit:") -> Screen.Edit(
        key.removePrefix("edit:").takeIf { it.isNotEmpty() }
    )
    key == "privacy" -> Screen.Privacy
    else -> Screen.Home
}

@Composable
fun UntilApp(
    openCountdownId: String?,
    onOpenHandled: () -> Unit,
    onRequestWidget: (String?) -> Unit,
) {
    val colors = LocalUntilColors.current
    val context = LocalContext.current
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
    val repository = remember { AppRepository(context) }
    val countdowns by repository.countdowns.collectAsStateWithLifecycle()
    val today = rememberToday()
    val sorted = remember(countdowns, today) { sortForDisplay(countdowns, today) }
    val stack = rememberSaveable(
        saver = listSaver(
            save = { list -> list.map { it.saveKey } },
            restore = { keys ->
                mutableStateListOf<Screen>().apply {
                    keys.forEach { add(screenFromKey(it)) }
                }
            }
        )
    ) { mutableStateListOf<Screen>(Screen.Home) }

    LaunchedEffect(openCountdownId) {
        val id = openCountdownId ?: return@LaunchedEffect
        if (repository.find(id) != null) {
            stack.clear()
            stack.add(Screen.Home)
            stack.add(Screen.Detail(id))
        }
        onOpenHandled()
    }

    BackHandler(enabled = stack.size > 1) {
        stack.removeAt(stack.lastIndex)
    }

    Surface(modifier = Modifier.fillMaxSize(), color = colors.background) {
        Box(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            AnimatedContent(
                targetState = stack.last(),
                transitionSpec = {
                    val forward = targetState.depth > initialState.depth
                    val enter = slideInHorizontally(animationSpec = tween(320)) { width ->
                        direction * (if (forward) width / 10 else -width / 10)
                    } + fadeIn(tween(240))
                    val exit = slideOutHorizontally(animationSpec = tween(320)) { width ->
                        direction * (if (forward) -width / 14 else width / 14)
                    } + fadeOut(tween(180))
                    enter togetherWith exit
                },
                label = "screens",
            ) { screen ->
                when (screen) {
                    is Screen.Home -> HomeScreen(
                        countdowns = sorted,
                        today = today,
                        onNew = { stack.add(Screen.Edit(null)) },
                        onOpen = { stack.add(Screen.Detail(it)) },
                        onAddWidget = { onRequestWidget(sorted.firstOrNull()?.id) },
                        onPrivacy = { stack.add(Screen.Privacy) },
                    )

                    is Screen.Detail -> DetailScreen(
                        countdown = repository.find(screen.id),
                        today = today,
                        onBack = { stack.removeAt(stack.lastIndex) },
                        onEdit = { stack.add(Screen.Edit(screen.id)) },
                        onDelete = {
                            repository.delete(screen.id)
                            stack.removeAt(stack.lastIndex)
                        },
                        onAddWidget = { onRequestWidget(screen.id) },
                    )

                    is Screen.Edit -> EditScreen(
                        initial = repository.find(screen.id),
                        onCancel = { stack.removeAt(stack.lastIndex) },
                        onSave = { title, date, time, colorKey ->
                            repository.save(screen.id, title, date, time, colorKey)
                            stack.removeAt(stack.lastIndex)
                        },
                    )

                    Screen.Privacy -> PrivacyScreen(
                        onBack = { stack.removeAt(stack.lastIndex) },
                    )
                }
            }
        }
    }
}
