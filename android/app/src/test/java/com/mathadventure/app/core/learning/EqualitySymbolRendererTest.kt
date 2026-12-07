package com.mathadventure.app.core.learning
import org.junit.Assert.assertEquals
import org.junit.Test
class EqualitySymbolRendererTest {
 @Test fun equalitySymbolUsesTapChoiceAndExactChoiceEvaluation() {
  val renderer=ActivityRendererRegistry.require("equality_symbol")
  assertEquals(setOf("tap_select"),renderer.supportedResponseModes)
  assertEquals(setOf("exact_choice"),renderer.expectedAnswerTypes)
  assertEquals(EvaluationResult.CORRECT,ActivityAnswerEvaluator.evaluate(ExpectedAnswer.ExactChoice(setOf("equal")),ActivityResponse.ExactChoice("equal")))
  assertEquals(EvaluationResult.INCORRECT,ActivityAnswerEvaluator.evaluate(ExpectedAnswer.ExactChoice(setOf("equal")),ActivityResponse.ExactChoice("different")))
 }
}
