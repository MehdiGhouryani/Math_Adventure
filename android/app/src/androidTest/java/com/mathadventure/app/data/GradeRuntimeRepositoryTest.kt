package com.mathadventure.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mathadventure.app.data.content.GradeCatalogRepository
import com.mathadventure.app.data.content.CurriculumMapRepository
import com.mathadventure.app.data.content.GradeRuntimeRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GradeRuntimeRepositoryTest {
    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun gradeOneResolvesOnlyItsManifestCurriculumGraphAndContentPack() {
        val catalog = GradeCatalogRepository(context).load()
        val grade = catalog.grade("grade-1") ?: error("Grade 1 is missing from the catalog")
        val runtime = GradeRuntimeRepository(context).load(grade)
        val pack = runtime.contentRepository.loadPack()

        assertEquals("grade-1", runtime.manifest.gradeId)
        assertEquals("grade-1", runtime.curriculumMap.gradeId)
        assertEquals(1, runtime.curriculumMap.gradeLevel)
        assertEquals(1, pack.grade)
        assertEquals(runtime.subject.expectedPackId, pack.packId)
        assertEquals(runtime.subject.expectedContentReleaseId, pack.contentReleaseId)
        assertEquals(runtime.subject.expectedContentSchemaVersion, pack.schemaVersion)
        assertEquals(runtime.subject.expectedSkillGraphId, pack.skillGraph.graphId)
        assertEquals(runtime.manifest.curriculumVersionId, pack.curriculumVersionId)
        assertNotNull(pack.lessons.firstOrNull())
    }

    @Test
    fun gradeWithoutManifestCannotResolveAnotherGradesContent() {
        val catalog = GradeCatalogRepository(context).load()
        val gradeTwo = catalog.grade("grade-2") ?: error("Grade 2 is missing from the catalog")

        try {
            GradeRuntimeRepository(context).load(gradeTwo)
            fail("A grade without a manifest must not load Grade 1 content")
        } catch (expected: IllegalArgumentException) {
            // Expected: the selected grade is unavailable and has no manifest reference.
        }
    }
    @Test
    fun gradeOneCurriculumCannotBeLoadedForGradeTwo() {
        try {
            CurriculumMapRepository(
                context = context,
                assetName = "grade1_curriculum_map.v1.json",
                expectedGradeId = "grade-2",
                expectedGradeLevel = 2,
            ).load()
            fail("A Grade 1 curriculum must not be accepted as Grade 2")
        } catch (expected: IllegalArgumentException) {
            // Expected: the curriculum asset declares its own Grade 1 identity.
        }
    }

}
