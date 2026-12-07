package com.mathadventure.app.ui
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EqualitySymbolBoardTest {
 @get:Rule val composeRule=createComposeRule()
 @Test fun equalQuantitiesOfferEqualsGlyphAndSubmitInRtl(){
  var selected:String?=null
  composeRule.setContent {
   CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    MaterialTheme { Surface {
     EqualitySymbolBoard(4,4,"گروه نخست","گروه دوم","bead.teal",listOf("equal","different"),true){selected=it}
    } }
   }
  }
  composeRule.onNodeWithContentDescription("نماد مساوی").assertExists().performClick()
  composeRule.onNodeWithText("برابر نیستند").assertExists()
  composeRule.runOnIdle{assertEquals("equal",selected)}
 }
 @Test fun unequalChoiceUsesWordsAndDoesNotShowInequalityGlyph(){
  var selected:String?=null
  composeRule.setContent {
   MaterialTheme { Surface {
    EqualitySymbolBoard(2,3,"گروه نخست","گروه دوم","leaf.token",listOf("equal","different"),true){selected=it}
   } }
  }
  composeRule.onNodeWithText("≠").assertDoesNotExist()
  composeRule.onNodeWithContentDescription("گروه‌ها برابر نیستند").performClick()
  composeRule.runOnIdle{assertEquals("different",selected)}
 }
}
