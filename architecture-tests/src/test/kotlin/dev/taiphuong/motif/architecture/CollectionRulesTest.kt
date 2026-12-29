package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

private const val DESIGN_DOMAIN = "domain/design/src/commonMain/kotlin/dev/taiphuong/motif/domain/design"
private const val COLLECTION_NAME = "$DESIGN_DOMAIN/rule/CollectionName.kt"
private const val NAME_CHECK = "checkCollectionName"
private const val NAME_CHECK_DECLARATION = "fun $NAME_CHECK("

class CollectionRulesTest {
    private val nameCheck = nameOutsideStrings(NAME_CHECK)
    private val useCasesThatCheckTheName = setOf(
        "$DESIGN_DOMAIN/usecase/CreateCollection.kt",
        "$DESIGN_DOMAIN/usecase/RenameCollection.kt",
    )
    private val sources = productionCodeFiles.associate { pathInProject(it) to it.readText() }

    @Test
    fun `the rule reads the declaration of the name check and both use cases that call it`() {
        assertTrue(NAME_CHECK_DECLARATION in sources.getValue(COLLECTION_NAME))
        assertTrue(useCasesThatCheckTheName.all { nameCheck.containsMatchIn(sources.getValue(it)) })
    }

    @Test
    fun `only CreateCollection and RenameCollection check the name of a collection`() {
        assertEquals(
            emptyList(),
            otherFilesThatCheckTheName(sources),
            "The name of a collection is checked where it is written, by CreateCollection and RenameCollection. " +
                "A screen shows the CollectionNameProblem that comes back.",
        )
    }

    @Test
    fun `another caller of the name check is found, and the use cases, the declaration and a string are not`() {
        val screen = "feature/library/impl/src/commonMain/kotlin/Planted.kt"
        val samePackage = "$DESIGN_DOMAIN/Planted.kt"
        val string = "$DESIGN_DOMAIN/PlantedString.kt"
        val call = "val check = $NAME_CHECK(typedName, otherNames)"
        val files = useCasesThatCheckTheName.associateWith { call } + mapOf(
            screen to "import dev.taiphuong.motif.domain.design.$NAME_CHECK",
            samePackage to call,
            string to "val name = \"$NAME_CHECK\"",
            COLLECTION_NAME to "$NAME_CHECK_DECLARATION typedName: String): CollectionNameCheck {",
        )

        assertEquals(listOf(screen, samePackage), otherFilesThatCheckTheName(files))
    }

    @Test
    fun `a call next to the declaration of the name check is found`() {
        val files = mapOf(
            COLLECTION_NAME to "$NAME_CHECK_DECLARATION typedName: String) {}\nval check = $NAME_CHECK(\"Jazz\")",
        )

        assertEquals(listOf(COLLECTION_NAME), otherFilesThatCheckTheName(files))
    }

    private fun otherFilesThatCheckTheName(files: Map<String, String>): List<String> = files
        .filterKeys { it !in useCasesThatCheckTheName }
        .filterValues { nameCheck.containsMatchIn(it.replace(NAME_CHECK_DECLARATION, "")) }
        .keys.toList()
}
