package com.mathadventure.app.ui

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mathadventure.app.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LessonSceneArtworkTest {

    @Test
    fun everyWorldTwoDraftLessonUsesTheCampWorldArtwork() {
        val worldTwoLessons = listOf(
            "g1-world2-combine-001",
            "g1-world2-remove-001",
            "g1-world2-repeat-pattern-001",
            "g1-world2-symmetry-001",
            "g1-world2-number-symbols-1-2-001",
            "g1-world2-number-trace-1-2-001",
            "g1-world2-number-symbols-3-4-001",
            "g1-world2-data-grid-001",
            "g1-world2-length-compare-001",
            "g1-world2-measure-clips-001",
            "g1-world2-number-five-001",
            "g1-world2-zero-001",
            "g1-world2-number-six-seven-001",
            "g1-world2-compare-six-seven-001",
            "g1-world2-repeat-pattern-1-2-001",
            "g1-world2-symmetry-five-001",
            "g1-world2-measure-cubes-001",
            "g1-world2-symmetry-line-001",
        )

        worldTwoLessons.forEach { lessonId ->
            val artwork = lessonSceneArtwork(lessonId)
            assertEquals(lessonId, R.drawable.world_number_camp, artwork.resourceId)
            assertEquals(lessonId, "صحنهٔ اردوگاه ماجراجویی دنیای دوم", artwork.descriptionFa)
        }
    }


    @Test
    fun everyWorldThreeSection15DraftLessonUsesTheSymbolCityWorldArtwork() {
        val section15Lessons = listOf(
            "g1-world3-group-sets-001",
            "g1-world3-build-ten-bundle-001",
            "g1-world3-ten-and-zero-ones-001",
            "g1-world3-page103-ten-and-some-001",
            "g1-world3-page103-magic-grid-001",
            "g1-world3-page104-border-pattern-001",
            "g1-world3-page104-mirror-symmetry-001",
            "g1-world3-page104-tree-height-001",
            "g1-world3-page105-ruler-connect-shapes-001",
        )

        section15Lessons.forEach { lessonId ->
            val artwork = lessonSceneArtwork(lessonId)
            assertEquals(lessonId, R.drawable.world_symbol_city, artwork.resourceId)
            assertEquals(
                lessonId,
                "صحنهٔ مشترک شهر نشانه‌ها برای درس‌های بخش پانزدهم؛ ابزار و هدف هر تمرین در برگهٔ آموزشی جداگانه نمایش داده می‌شود",
                artwork.descriptionFa,
            )
        }
    }

    @Test
    fun existingWorldOneSceneMappingAndUnknownFallbackRemainStable() {
        assertEquals(
            R.drawable.stage_scene_counting,
            lessonSceneArtwork("g1-counting-001").resourceId,
        )
        assertEquals(
            R.drawable.stage_scene_celebration,
            lessonSceneArtwork("unknown-lesson").resourceId,
        )
    }
}
