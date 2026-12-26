package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

private const val DATABASE_MODULE = "core/database/"
private const val DATA_MODULES = "data/"

class DatabaseRulesTest {
    private val databaseTools =
        Regex("""\b(androidx\.room3|net\.zetetic|android\.security\.keystore|AndroidKeyStore)\b""")
    private val databaseModule = Regex("""\bdev\.taiphuong\.motif\.core\.database\b""")
    private val logCall =
        Regex("""\b(android\.util\.(Log\b|\*)|java\.util\.logging|timber|Log\.\w+\(|print(ln)?\(|printStackTrace)""")

    private val sources = productionCodeFiles.map { SourceFile(pathInProject(it), it.readText()) }

    @Test
    fun `the rules read the files of the database module`() {
        assertTrue(sources.any { it.path.startsWith(DATABASE_MODULE) && databaseTools.containsMatchIn(it.text) })
    }

    @Test
    fun `only the database module names Room, SQLCipher or the Keystore`() {
        assertEquals(
            emptyList(),
            filesThatNameDatabaseTools(sources),
            "Room, SQLCipher and the Android Keystore stay in :core:database. Ask it for a DAO.",
        )
    }

    @Test
    fun `only data modules use the database module`() {
        assertEquals(
            emptyList(),
            filesThatUseTheDatabaseModule(sources),
            "Screens and domain modules get their data from a repository interface of a domain module.",
        )
    }

    @Test
    fun `the database module never logs`() {
        assertEquals(
            emptyList(),
            databaseFilesThatLog(sources),
            ":core:database holds the passphrase of the database, so it has no log line at all.",
        )
    }

    @Test
    fun `a file that breaks a rule is found, and a file that keeps it is not`() {
        val feature = "feature/feed/impl/src/main/kotlin/Planted.kt"
        val data = "data/design/src/main/kotlin/Planted.kt"
        val database = "core/database/src/main/kotlin/Planted.kt"

        assertEquals(
            listOf(feature, feature, feature, data),
            filesThatNameDatabaseTools(
                listOf(
                    SourceFile(feature, "import androidx.room3.Room"),
                    SourceFile(feature, "import net.zetetic.database.sqlcipher.SQLiteDatabase"),
                    SourceFile(feature, "import android.security.keystore.KeyProperties"),
                    SourceFile(data, "import androidx.room3.Dao"),
                    SourceFile(database, "import androidx.room3.Room"),
                ),
            ),
        )
        assertEquals(
            listOf(feature),
            filesThatUseTheDatabaseModule(
                listOf(feature, data, database)
                    .map { SourceFile(it, "import dev.taiphuong.motif.core.database.DesignDao") },
            ),
        )
        assertEquals(
            listOf(database, database),
            databaseFilesThatLog(
                listOf(
                    SourceFile(database, "import android.util.Log"),
                    SourceFile(database, "println(key)"),
                    SourceFile(database, "val rows = dao.count()"),
                    SourceFile(data, "import android.util.Log"),
                ),
            ),
        )
    }

    private fun filesThatNameDatabaseTools(files: List<SourceFile>): List<String> = files
        .filter { databaseTools.containsMatchIn(it.text) && !it.path.startsWith(DATABASE_MODULE) }
        .map { it.path }

    private fun filesThatUseTheDatabaseModule(files: List<SourceFile>): List<String> = files
        .filter { databaseModule.containsMatchIn(it.text) }
        .map { it.path }
        .filterNot { it.startsWith(DATABASE_MODULE) || it.startsWith(DATA_MODULES) }

    private fun databaseFilesThatLog(files: List<SourceFile>): List<String> = files
        .filter { it.path.startsWith(DATABASE_MODULE) && logCall.containsMatchIn(it.text) }
        .map { it.path }

    private class SourceFile(val path: String, val text: String)
}
