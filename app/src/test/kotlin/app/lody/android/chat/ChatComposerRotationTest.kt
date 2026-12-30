package app.lody.android.chat

import android.app.Application
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import app.lody.android.designsystem.LodyTheme
import app.lody.android.home.LocalLodyWindowMetrics
import app.lody.android.home.LodyWindowMetrics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, sdk = [34], qualifiers = "en-rUS-w640dp-h960dp-xxhdpi")
class ChatComposerRotationTest {
    @get:Rule val compose = createComposeRule()

    private val portraitTablet = LodyWindowMetrics(640f, 960f)
    private val landscapeTablet = LodyWindowMetrics(960f, 640f)

    @Test
    fun focusedComposerInsideScaffoldSurvivesCompactAndSplitMove() {
        var metrics by mutableStateOf(portraitTablet)
        var prompt by mutableStateOf(TextFieldValue("rotation draft"))
        var focused by mutableStateOf(false)
        val focusRequester = FocusRequester()

        compose.setContent {
            LodyTheme(darkTheme = false) {
                val conversationPane = remember {
                    movableContentOf {
                        Box(Modifier.fillMaxSize()) {
                            Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0)) { padding ->
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .padding(padding)
                                        .consumeWindowInsets(padding)
                                        .imePadding(),
                                ) {
                                    Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
                                        Box(Modifier.fillMaxWidth()) {
                                            Column(Modifier.fillMaxWidth()) {
                                                Column(Modifier.fillMaxWidth()) {
                                                    ChatComposer(
                                                        prompt = prompt,
                                                        onPromptChange = { prompt = it },
                                                        onFocusChange = { focused = it },
                                                        focusRequester = focusRequester,
                                                        enabled = true,
                                                        agentCliType = "claude",
                                                        agentType = "claude",
                                                        roleEmoji = null,
                                                        roleName = null,
                                                        agentName = "Claude",
                                                        face = listOf("Sonnet", "High"),
                                                        mode = null,
                                                        modeLabel = null,
                                                        plan = false,
                                                        fast = false,
                                                        onRunConfig = {},
                                                        stoppable = false,
                                                        stopping = false,
                                                        attachments = emptyList(),
                                                        onPickPhotos = {},
                                                        onPickFiles = {},
                                                        onRemoveAttachment = {},
                                                        onSend = {},
                                                        onStop = {},
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                CompositionLocalProvider(LocalLodyWindowMetrics provides metrics) {
                    if (metrics.layout.isRegular) {
                        Row(Modifier.fillMaxSize()) {
                            Box(Modifier.width(280.dp).fillMaxHeight())
                            Box(Modifier.weight(1f).fillMaxHeight()) { conversationPane() }
                        }
                    } else {
                        AnimatedContent(targetState = "session-1", label = "compact-nav") { destination ->
                            if (destination == "session-1") {
                                Box(Modifier.fillMaxSize()) { conversationPane() }
                            }
                        }
                    }
                }
            }
        }

        val fieldNode = compose.onNodeWithContentDescription("Work with Claude")
        fieldNode.performClick()
        compose.waitForIdle()
        assertTrue("Precondition: composer is focused", focused)
        fieldNode.assertIsFocused()

        // Move Compact -> Regular.Wide (portrait -> landscape on 640x960 tablet).
        compose.runOnUiThread { metrics = landscapeTablet }
        compose.waitForIdle()
        assertEquals("rotation draft", prompt.text)
        fieldNode.assertIsFocused()

        // Move Regular.Wide -> Compact (landscape -> portrait).
        compose.runOnUiThread { metrics = portraitTablet }
        compose.waitForIdle()
        assertEquals("rotation draft", prompt.text)
        fieldNode.assertIsFocused()
    }

    @Test
    fun focusedComposerInsideScaffoldSurvivesMoveWithSimultaneousCollapse() {
        var metrics by mutableStateOf(portraitTablet)
        var prompt by mutableStateOf(TextFieldValue("hello"))
        var focused by mutableStateOf(false)
        var clearFocusAction: (() -> Unit)? = null
        val focusRequester = FocusRequester()

        compose.setContent {
            LodyTheme(darkTheme = false) {
                val focusManager = LocalFocusManager.current
                clearFocusAction = { focusManager.clearFocus() }
                val conversationPane = remember {
                    movableContentOf {
                        Box(Modifier.fillMaxSize()) {
                            Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0)) { padding ->
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .padding(padding)
                                        .consumeWindowInsets(padding)
                                        .imePadding(),
                                ) {
                                    Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
                                        Box(Modifier.fillMaxWidth()) {
                                            Column(Modifier.fillMaxWidth()) {
                                                Column(Modifier.fillMaxWidth()) {
                                                    ChatComposer(
                                                        prompt = prompt,
                                                        onPromptChange = { prompt = it },
                                                        onFocusChange = { focused = it },
                                                        focusRequester = focusRequester,
                                                        enabled = true,
                                                        agentCliType = "codex",
                                                        agentType = "codex",
                                                        roleEmoji = null,
                                                        roleName = null,
                                                        agentName = "Codex",
                                                        face = listOf("GPT-5"),
                                                        mode = null,
                                                        modeLabel = null,
                                                        plan = false,
                                                        fast = false,
                                                        onRunConfig = {},
                                                        stoppable = false,
                                                        stopping = false,
                                                        attachments = emptyList(),
                                                        onPickPhotos = {},
                                                        onPickFiles = {},
                                                        onRemoveAttachment = {},
                                                        onSend = {},
                                                        onStop = {},
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                CompositionLocalProvider(LocalLodyWindowMetrics provides metrics) {
                    if (metrics.layout.isRegular) {
                        Row(Modifier.fillMaxSize()) {
                            Box(Modifier.width(280.dp).fillMaxHeight())
                            Box(Modifier.weight(1f).fillMaxHeight()) { conversationPane() }
                        }
                    } else {
                        AnimatedContent(targetState = "session-1", label = "compact-nav") { destination ->
                            if (destination == "session-1") {
                                Box(Modifier.fillMaxSize()) { conversationPane() }
                            }
                        }
                    }
                }
            }
        }

        val fieldNode = compose.onNodeWithContentDescription("Work with Codex")
        fieldNode.performClick()
        compose.waitForIdle()
        assertTrue(focused)

        // Simulate rotation + simultaneous IME/focus collapse frame by frame.
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread {
            clearFocusAction?.invoke()
            metrics = landscapeTablet
        }
        repeat(10) { compose.mainClock.advanceTimeByFrame() }
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()

        // Re-focus in landscape, then rotate back to portrait with simultaneous collapse.
        fieldNode.performClick()
        compose.waitForIdle()
        assertTrue(focused)

        compose.mainClock.autoAdvance = false
        compose.runOnUiThread {
            clearFocusAction?.invoke()
            metrics = portraitTablet
        }
        repeat(10) { compose.mainClock.advanceTimeByFrame() }
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals("hello", prompt.text)
    }

    @Test
    fun attachmentExpandedComposerInsideScaffoldSurvivesMoveAndCollapse() {
        var metrics by mutableStateOf(portraitTablet)
        var attachments by mutableStateOf(
            listOf(
                PendingAttachment(
                    id = "att-1",
                    uri = Uri.parse("file:///tmp/sample.txt"),
                    name = "sample.txt",
                    mime = "text/plain",
                    size = 64L,
                    image = false,
                ),
            ),
        )

        compose.setContent {
            LodyTheme(darkTheme = false) {
                val conversationPane = remember {
                    movableContentOf {
                        Box(Modifier.fillMaxSize()) {
                            Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0)) { padding ->
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .padding(padding)
                                        .consumeWindowInsets(padding)
                                        .imePadding(),
                                ) {
                                    Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
                                        Box(Modifier.fillMaxWidth()) {
                                            Column(Modifier.fillMaxWidth()) {
                                                Column(Modifier.fillMaxWidth()) {
                                                    ChatComposer(
                                                        prompt = TextFieldValue(""),
                                                        onPromptChange = {},
                                                        onFocusChange = {},
                                                        enabled = true,
                                                        agentCliType = "claude",
                                                        agentType = "claude",
                                                        roleEmoji = null,
                                                        roleName = null,
                                                        agentName = "Claude",
                                                        face = listOf("Sonnet"),
                                                        mode = null,
                                                        modeLabel = null,
                                                        plan = false,
                                                        fast = false,
                                                        onRunConfig = {},
                                                        stoppable = false,
                                                        stopping = false,
                                                        attachments = attachments,
                                                        onPickPhotos = {},
                                                        onPickFiles = {},
                                                        onRemoveAttachment = {},
                                                        onSend = {},
                                                        onStop = {},
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                CompositionLocalProvider(LocalLodyWindowMetrics provides metrics) {
                    if (metrics.layout.isRegular) {
                        Row(Modifier.fillMaxSize()) {
                            Box(Modifier.width(280.dp).fillMaxHeight())
                            Box(Modifier.weight(1f).fillMaxHeight()) { conversationPane() }
                        }
                    } else {
                        AnimatedContent(targetState = "session-1", label = "compact-nav") { destination ->
                            if (destination == "session-1") {
                                Box(Modifier.fillMaxSize()) { conversationPane() }
                            }
                        }
                    }
                }
            }
        }

        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread {
            attachments = emptyList()
            metrics = landscapeTablet
        }
        repeat(10) { compose.mainClock.advanceTimeByFrame() }
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
    }
}
