package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import org.junit.Test

private const val RATE_DESIGN =
    "domain/taste/src/commonMain/kotlin/dev/taiphuong/motif/domain/taste/usecase/RateDesign.kt"

class TasteRulesTest {
    private val repositoryWithSaves = Regex("""[dD]esignRepository|[cC]ollectionRepository""")
    private val saveNames = "save|unsave|saveCopy|saveCreated|addDesign"
    private val saves =
        Regex("""(?<!\bfun )\b($saveNames)\(|::($saveNames)\b""")
    private val hidesOrShows = Regex("""\b([dD]esigns?|\w*[rR]epository)(\.|::)(hide|show)\b""")
    private val sources = readAll(productionCodeFiles)

    @Test
    fun `the rule reads RateDesign and finds its seven writes`() {
        assertEquals(
            setOf("save(", "unsave(", "saveCopy(", "saveCreated(", "addDesign("),
            saves.findAll(sources.getValue(RATE_DESIGN)).map { it.value }.toSet(),
        )
        assertEquals(
            setOf("designRepository.hide", "designRepository.show"),
            hidesOrShows.findAll(sources.getValue(RATE_DESIGN)).map { it.value }.toSet(),
        )
        assertEquals(listOf(RATE_DESIGN), filesThatRate(sources.filterKeys { it == RATE_DESIGN }))
    }

    @Test
    fun `only RateDesign saves or hides a design or takes that back`() {
        assertEquals(
            emptyList(),
            filesThatRate(sources) - RATE_DESIGN,
            "A write that goes around RateDesign teaches the app nothing. Call RateDesign with a DesignRating.",
        )
    }

    @Test
    fun `each planted write is found, and a declaration, a report, a rating and another hide or show are not`() {
        val plantedWrites = listOf(
            "class A(val designRepository: DesignRepository) { suspend fun a() = designRepository.save(id) }",
            "class B(val designs: DesignRepository) { suspend fun b() = designs.unsave(id) }",
            "suspend fun c(designs: DesignRepository) = with(designs) { saveCopy(parent, recipe) }",
            "suspend fun e(designRepository: DesignRepository) = designRepository.saveCreated(recipe, text)",
            "class D(val collectionRepository: CollectionRepository) { val d = collectionRepository::addDesign }",
            "class F(val designRepository: DesignRepository) { suspend fun f() = designRepository.hide(id) }",
            "class G(val repository: DesignRepository) { val g = repository::show }",
        )
        val others = listOf(
            "interface DesignRepository { suspend fun save(id: DesignId): DesignWriteResult }",
            "class RoomCollectionRepository : CollectionRepository { override suspend fun addDesign(id: DesignId) {} }",
            "class RunModelBenchmark(val repository: BenchmarkRepository) { val saved = repository.save(report) }",
            "class E(val designRepository: DesignRepository) { suspend fun e() = rateDesign(DesignRating.Save(id)) }",
            "class H(val designs: DesignRepository, val sheet: SheetState) { suspend fun h() = sheet.hide() }",
            "class I(val designs: DesignRepository) { fun i() = show(text)\nfun show(text: String) = Unit }",
            "class J : DesignRepository { override suspend fun hide(id: DesignId) = setHiddenAt(id, now) }",
        )
        val files = (plantedWrites + others).associateBy { "Planted${it.hashCode()}.kt" }

        assertEquals(plantedWrites, filesThatRate(files).map(files::getValue))
    }

    private fun filesThatRate(files: Map<String, String>): List<String> =
        files.filterValues(repositoryWithSaves::containsMatchIn)
            .filterValues { saves.containsMatchIn(it) || hidesOrShows.containsMatchIn(it) }
            .keys.toList()
}
