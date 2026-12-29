package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import org.junit.Test

private const val RATE_DESIGN =
    "domain/taste/src/commonMain/kotlin/dev/taiphuong/motif/domain/taste/usecase/RateDesign.kt"

class TasteRulesTest {
    private val repositoryWithSaves = Regex("""[dD]esignRepository|[cC]ollectionRepository""")
    private val saves =
        Regex("""(?<!\bfun )\b(save|unsave|saveCopy|addDesign)\(|::(save|unsave|saveCopy|addDesign)\b""")
    private val sources = readAll(productionCodeFiles)

    @Test
    fun `the rule reads RateDesign and finds its four writes`() {
        assertEquals(
            setOf("save(", "unsave(", "saveCopy(", "addDesign("),
            saves.findAll(sources.getValue(RATE_DESIGN)).map { it.value }.toSet(),
        )
        assertEquals(listOf(RATE_DESIGN), filesThatSave(sources.filterKeys { it == RATE_DESIGN }))
    }

    @Test
    fun `only RateDesign saves a design or takes its save mark away`() {
        assertEquals(
            emptyList(),
            filesThatSave(sources) - RATE_DESIGN,
            "A save that goes around RateDesign teaches the app nothing. Call RateDesign with a DesignRating.",
        )
    }

    @Test
    fun `each planted save is found, and a declaration, a report and a rating are not`() {
        val plantedSaves = listOf(
            "class A(val designRepository: DesignRepository) { suspend fun a() = designRepository.save(id) }",
            "class B(val designs: DesignRepository) { suspend fun b() = designs.unsave(id) }",
            "suspend fun c(designs: DesignRepository) = with(designs) { saveCopy(parent, recipe) }",
            "class D(val collectionRepository: CollectionRepository) { val d = collectionRepository::addDesign }",
        )
        val others = listOf(
            "interface DesignRepository { suspend fun save(id: DesignId): DesignWriteResult }",
            "class RoomCollectionRepository : CollectionRepository { override suspend fun addDesign(id: DesignId) {} }",
            "class RunModelBenchmark(val repository: BenchmarkRepository) { val saved = repository.save(report) }",
            "class E(val designRepository: DesignRepository) { suspend fun e() = rateDesign(DesignRating.Save(id)) }",
        )
        val files = (plantedSaves + others).associateBy { "Planted${it.hashCode()}.kt" }

        assertEquals(plantedSaves, filesThatSave(files).map(files::getValue))
    }

    private fun filesThatSave(files: Map<String, String>): List<String> =
        filesThatName(saves, files.filterValues(repositoryWithSaves::containsMatchIn))
}
