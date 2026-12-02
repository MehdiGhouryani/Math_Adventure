package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mathadventure.app.core.learning.NumberTraceDraftCodec
import com.mathadventure.app.core.learning.NumberTraceStroke
import com.mathadventure.app.core.learning.NumberTraceTemplates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NumberWritingBoardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun tracingCanvasWorksInRtlAndSubmitsTheActualStroke() {
        var submitted: List<NumberTraceStroke>? = null
        var latestDraft: String? = null
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme {
                    Surface {
                        NumberWritingBoard(
                            number = 1,
                            enabled = true,
                            initialDraft = null,
                            onDraftChanged = { latestDraft = it },
                            onSubmit = { submitted = it },
                        )
                    }
                }
            }
        }

        val canvas = composeRule.onNodeWithContentDescription("بوم نوشتن رقم ۱")
        canvas.assertExists()
        canvas.performTouchInput {
            val centerX = width / 2f
            down(Offset(centerX, height * 0.18f))
            advanceEventTime(100)
            moveTo(Offset(centerX, height * 0.34f), delayMillis = 100)
            moveTo(Offset(centerX, height * 0.50f), delayMillis = 100)
            moveTo(Offset(centerX, height * 0.66f), delayMillis = 100)
            moveTo(Offset(centerX, height * 0.82f), delayMillis = 100)
            up()
        }
        composeRule.runOnIdle {
            assertTrue("RTL trace gesture must persist a versioned draft: $latestDraft", latestDraft.orEmpty().startsWith("nt1|"))
            assertEquals(1, NumberTraceDraftCodec.decode(latestDraft).size)
        }
        composeRule.onNodeWithText("بررسی مسیر").performClick()
        composeRule.runOnIdle {
            assertEquals(1, submitted?.size ?: 0)
            assertEquals(NumberTraceTemplates.pointsFor(1).first().y, submitted!!.first().points.first().y, 0.04f)
            assertEquals(NumberTraceTemplates.pointsFor(1).last().y, submitted!!.first().points.last().y, 0.04f)
        }
    }

    @Test
    fun traceActionsMeetMinimumTouchTarget() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    NumberWritingBoard(
                        number = 1,
                        enabled = true,
                        initialDraft = null,
                        onDraftChanged = {},
                        onSubmit = {},
                    )
                }
            }
        }
        composeRule.onNodeWithText("بازگردانی").assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithText("پاک‌کردن").assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithText("بررسی مسیر").assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun undoAndRestoredDraftRemainBounded() {
        val stored = NumberTraceDraftCodec.encode(listOf(NumberTraceStroke(NumberTraceTemplates.pointsFor(1))))
        var latestDraft = stored
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    NumberWritingBoard(
                        number = 1,
                        enabled = true,
                        initialDraft = stored,
                        onDraftChanged = { latestDraft = it },
                        onSubmit = {},
                    )
                }
            }
        }
        composeRule.onNodeWithContentDescription("بوم نوشتن رقم ۱").assertExists()
        composeRule.onNodeWithText("بازگردانی").performClick()
        composeRule.runOnIdle { assertEquals("", latestDraft) }
    }
}
