package dev.taiphuong.motif.architecture

import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

private const val DATABASE_MODULE = "core/database/"
private const val DATA_MODULES = "data/"
private const val IOS_FRAMEWORK_MODULE = "shared/"
private const val IOS_DATABASE_CODE = "core/database/src/iosMain/kotlin/dev/taiphuong/motif/core/database"
private const val IOS_PASSPHRASE = "$IOS_DATABASE_CODE/KeychainPassphrase.ios.kt"
private const val IOS_DRIVER = "$IOS_DATABASE_CODE/EncryptedDriver.ios.kt"

class DatabaseRulesTest {
    private val databaseCode = Regex("^$DATABASE_MODULE")
    private val iosFrameworkCode = Regex("^$IOS_FRAMEWORK_MODULE")
    private val screenCode = Regex("""^(feature/\w+/impl|core/ui|core/render)/""")
    private val databaseTools =
        Regex("""\b(androidx\.room3|net\.zetetic|android\.security\.keystore|AndroidKeyStore)\b""")
    private val databaseModule = Regex("""\bdev\.taiphuong\.motif\.core\.database\b""")
    private val logCall = Regex(
        """\b(android\.util\.(Log\b|\*)|java\.util\.logging|timber|Log\.\w+\(|print(ln)?\s*\(|printStackTrace""" +
            """|NSLogv?\b|_?os_log|OS_LOG|[fv]*printf\b)|::\s*print(ln)?\b""",
    )
    private val swiftLogCall = Regex(
        """\b(debugPrint|print|dump)\s*[()]|\bNSLogv?\b|\b_?os_log|\bLogger\s*\(|\bimport\s+(\w+\s+)?(os|OSLog)\b""",
    )
    private val keychain = Regex("""\bplatform\.Security\b|\bSecItem|\bkSec[A-Z]""")
    private val keychainSetting = Regex("""\bkSecAttr(Access|Synchronizable)\w*((,| to)\s+\w+)?""")
    private val cipherLibrary = Regex("""(?<![\w.])sqlcipher\s*\.""")
    private val swiftDatabaseTools = Regex("""\bSecurity\b|\bSecItem|\bkSec[A-Z]|(?i:sqlcipher|sqlite3)""")
    private val databaseLibraryOfXcode = Regex("sqlcipher|sqlite", RegexOption.IGNORE_CASE)
    private val bundledSqlite = Regex("""sqlite[-._]bundled""", RegexOption.IGNORE_CASE)
    private val plainDriver = Regex("""\bandroidx\.sqlite\.driver\b|\b(Native|Android|Bundled)SQLiteDriver\b""")
    private val systemSqlite = Regex("""-l["',\s]*sqlite3""")
    private val dependenciesOfHostTests =
        Regex("""getByName\("androidHostTest"\)\.dependencies\s*\{[^}]*\}""")
    private val settingsThatKeepTheKeyHere = listOf(
        "kSecAttrAccessible to kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly",
        "kSecAttrSynchronizable, kCFBooleanFalse",
    )
    private val versionCatalog = File(projectRoot, "gradle/libs.versions.toml")

    private val productionCode = readAll(productionCodeFiles)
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
            filesThatLog(databaseCode, sources),
            ":core:database holds the passphrase of the database, so it has no log line at all.",
        )
    }

    @Test
    fun `the module of the iOS framework never logs`() {
        assertEquals(
            emptyList(),
            filesThatLog(iosFrameworkCode, sources),
            "The texts of the user pass through :shared, and everybody with a cable can read the log. Take the log " +
                "line out.",
        )
    }

    @Test
    fun `the rule for the screens reads features, the grid and the renderer`() {
        val modules = listOf("feature/detail/impl/", "feature/settings/impl/", "core/ui/", "core/render/")

        assertEquals(
            modules,
            modules.filter { module ->
                sources.any { it.path.startsWith(module) && screenCode.containsMatchIn(it.path) }
            },
        )
    }

    @Test
    fun `no module that draws designs or screens logs`() {
        assertEquals(
            emptyList(),
            filesThatLog(screenCode, sources),
            "The texts of the user pass through the screens, and everybody with a cable can read the log. Take the " +
                "log line out.",
        )
    }

    @Test
    fun `a screen, the grid and the renderer that log are found, and an api module and a quiet screen are not`() {
        val offenders = listOf(
            "feature/detail/impl/src/commonMain/kotlin/Planted.kt",
            "feature/settings/impl/src/commonMain/kotlin/Planted.kt",
            "core/ui/src/commonMain/kotlin/Planted.kt",
            "core/render/src/iosMain/kotlin/Planted.ios.kt",
        ).map { SourceFile(it, "println(prompt)") }
        val others = listOf(
            SourceFile("feature/detail/api/src/commonMain/kotlin/Planted.kt", "println(prompt)"),
            SourceFile("feature/feed/impl/src/commonMain/kotlin/Planted.kt", "Text(prompt)"),
        )

        assertEquals(offenders.map { it.path }, filesThatLog(screenCode, offenders + others))
    }

    @Test
    fun `no Swift file logs`() {
        assertEquals(
            emptyList(),
            filesThatName(swiftLogCall, readAll(swiftFiles)),
            "The iOS app shows the texts of the user, and everybody with a cable can read the log. Take the log " +
                "line out.",
        )
    }

    @Test
    fun `only KeychainPassphrase names the Keychain`() {
        assertEquals(
            listOf(IOS_PASSPHRASE),
            filesThatName(keychain, productionCode),
            "The Keychain of iOS holds the passphrase of the database. Leave it to KeychainPassphrase in " +
                ":core:database.",
        )
    }

    @Test
    fun `the Keychain item stays on this device and out of iCloud`() {
        assertEquals(
            settingsThatKeepTheKeyHere,
            settingsOfTheKeychainItem(productionCode.getValue(IOS_PASSPHRASE)),
            "The passphrase of the database never leaves the device. Give its item only these two settings, each once.",
        )
    }

    @Test
    fun `only EncryptedDriver of iOS names the C library of SQLCipher`() {
        assertEquals(
            listOf(IOS_DRIVER),
            filesThatName(cipherLibrary, productionCode),
            "EncryptedDriver.ios.kt gives the key to every connection. Ask :core:database for a DAO.",
        )
    }

    @Test
    fun `no Swift file names the Keychain, SQLCipher or SQLite`() {
        assertEquals(
            emptyList(),
            filesThatName(swiftDatabaseTools, readAll(swiftFiles)),
            "The database and its passphrase are shared Kotlin code. Call a function of :shared from Swift.",
        )
    }

    @Test
    fun `the Xcode project only links SQLCipher`() {
        assertEquals(
            emptyList(),
            projectsThatDoMoreThanLink(readAll(xcodeProjects + xcodeSettings)),
            "The task embedCipherForXcode of :shared fetches the library, checks it and copies it into the app. " +
                "Leave only the linker flag -framework SQLCipher in the project file, with no package, no file of " +
                "the library and no other SQLite.",
        )
    }

    @Test
    fun `no production code names a driver of SQLite without encryption`() {
        assertEquals(
            emptyList(),
            filesThatName(plainDriver, productionCode),
            "The drivers of androidx.sqlite do not encrypt. Open the database with EncryptedDriver of :core:database.",
        )
    }

    @Test
    fun `no build file links the SQLite of iOS`() {
        assertEquals(
            emptyList(),
            filesThatName(systemSqlite, readAll(buildFiles + cinteropDefinitions)),
            "The SQLite of iOS does not encrypt. Link only SQLCipher.",
        )
    }

    @Test
    fun `only the tests on the computer use the SQLite without encryption`() {
        assertEquals(
            emptyList(),
            buildFilesWithBundledSqlite(readAll(buildFiles)),
            "sqlite-bundled does not encrypt. It is only for the dependencies of androidHostTest. The app opens its " +
                "database with SQLCipher.",
        )
    }

    @Test
    fun `the version catalog names the SQLite without encryption in its alias`() {
        assertEquals(
            emptyList(),
            hiddenAliasesOfBundledSqlite(readAll(listOf(versionCatalog)).values.single()),
            "Keep sqlite-bundled in the alias, so that the rule above sees it in a build file.",
        )
    }

    @Test
    fun `a file that breaks a rule is found, and a file that keeps it is not`() {
        val feature = "feature/feed/impl/src/commonMain/kotlin/Planted.kt"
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
            filesThatLog(
                databaseCode,
                listOf(
                    SourceFile(database, "import android.util.Log"),
                    SourceFile(database, "println(key)"),
                    SourceFile(database, "val rows = dao.count()"),
                    SourceFile(data, "import android.util.Log"),
                ),
            ),
        )
    }

    @Test
    fun `every log call is found, and a name that only looks like one is not`() {
        val shared = "shared/src/iosMain/kotlin/Planted.kt"
        val logCalls = listOf(
            "import platform.Foundation.NSLog",
            "platform.Foundation.NSLog(\"%@\", key)",
            "import platform.darwin._os_log_internal",
            "os_log(\"key\")",
            "print(key)",
            "kotlin.io.println(key)",
            "key.also(::println)",
            "platform.posix.printf(key)",
        )
        val others = listOf("printDesign(design)", "blueprint(design)", "footprint(size)", "val print = 1")

        assertEquals(
            logCalls,
            (logCalls + others).filter {
                filesThatLog(iosFrameworkCode, listOf(SourceFile(shared, it))).isNotEmpty()
            },
        )
    }

    @Test
    fun `a Swift file that logs is found, and other Swift code is not`() {
        val offenders = listOf(
            "print(design.title)",
            "titles.forEach(print)",
            "debugPrint(design)",
            "dump(design)",
            "NSLog(\"%@\", title)",
            "os_log(\"%{public}@\", title)",
            "let logger = Logger(subsystem: name, category: name)",
            "import os",
            "import os.log",
            "import struct os.Logger",
            "import OSLog",
        )
        val others = listOf("import SwiftUI", "blueprint(design)", "let print = 1", "Text(\"Logger\")", "import osaka")

        assertEquals(offenders, (offenders + others).filter { swiftLogCall.containsMatchIn(it) })
    }

    @Test
    fun `a Keychain item that can leave the device is found, and imports are not`() {
        val access = "kSecAttrAccessible to kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly"
        val synchronizable = "CFDictionaryAddValue(query, kSecAttrSynchronizable, kCFBooleanFalse)"
        val kept = "import platform.Security.kSecAttrAccessible\n$access,\n$synchronizable"
        val offenders = listOf(
            access,
            synchronizable,
            kept.replace("ThisDeviceOnly", ""),
            kept.replace("AfterFirstUnlock", "WhenUnlocked"),
            kept.replace("kCFBooleanFalse", "kCFBooleanTrue"),
            "$kept\nkSecAttrSynchronizable to kCFBooleanTrue",
            "$kept\nval access = kSecAttrAccessibleAlways",
        )

        assertEquals(
            offenders,
            (offenders + kept).filter { settingsOfTheKeychainItem(it) != settingsThatKeepTheKeyHere },
        )
    }

    @Test
    fun `a driver of SQLite without encryption is found, and other parts of androidx sqlite are not`() {
        val offenders = listOf(
            "import androidx.sqlite.driver.NativeSQLiteDriver",
            "import androidx.sqlite.driver.*",
            "val driver = androidx.sqlite.driver.AndroidSQLiteDriver()",
            "import androidx.sqlite.driver.bundled.BundledSQLiteDriver",
            "setDriver(NativeSQLiteDriver())",
        )
        val others = listOf(
            "import androidx.sqlite.SQLiteDriver",
            "import net.zetetic.database.sqlcipher.driver.SQLCipherDriver",
            "setDriver(EncryptedDriver(passphrase))",
        )

        assertEquals(offenders, (offenders + others).filter { plainDriver.containsMatchIn(it) })
    }

    @Test
    fun `a linker flag for the SQLite of iOS is found, and the one for SQLCipher is not`() {
        val offenders = listOf(
            "linkerOpts(\"-lsqlite3\")",
            "linkerOpts(\"-l\", \"sqlite3\")",
            "linkerOpts = -l sqlite3",
        )
        val others = listOf("linkerOpts(\"-framework\", \"SQLCipher\")", "implementation(libs.androidx.sqlite)")

        assertEquals(offenders, (offenders + others).filter { systemSqlite.containsMatchIn(it) })
    }

    @Test
    fun `a second file that names the Keychain is found, and the Keystore of Android is not`() {
        val offenders = mapOf(
            "core/database/src/iosMain/kotlin/Planted.ios.kt" to "import platform.Security.SecItemDelete",
            "shared/src/iosMain/kotlin/Wildcard.kt" to "import platform.Security.*",
            "shared/src/iosMain/kotlin/FullName.kt" to "val status = platform.Security.SecItemAdd(query, null)",
            "data/settings/src/iosMain/kotlin/Planted.ios.kt" to "val key = kSecValueData",
        )
        val others = mapOf(
            "core/database/src/androidMain/kotlin/Cipher.android.kt" to "import java.security.KeyStore",
            "feature/settings/impl/src/commonMain/kotlin/Rows.kt" to "val SecurityRow = SecondItem()",
        )

        assertEquals(offenders.keys.toList(), filesThatName(keychain, offenders + others))
    }

    @Test
    fun `a second file that names the C library of SQLCipher is found, and the library of Android is not`() {
        val offenders = mapOf(
            "core/database/src/iosMain/kotlin/Planted.ios.kt" to "import sqlcipher.sqlite3_key",
            "data/design/src/iosMain/kotlin/Planted.ios.kt" to "import sqlcipher.*",
            "shared/src/iosMain/kotlin/Planted.kt" to "sqlcipher.sqlite3_open_v2(path, opened.ptr, 0, null)",
        )
        val others = mapOf(
            "core/database/src/androidMain/kotlin/Driver.android.kt" to
                "import net.zetetic.database.sqlcipher.driver.SQLCipherDriver\nval name = \"sqlcipher\"",
        )

        assertEquals(offenders.keys.toList(), filesThatName(cipherLibrary, offenders + others))
    }

    @Test
    fun `a Swift file that names the Keychain or a database is found, and other Swift code is not`() {
        val offenders = listOf(
            "import Security",
            "import struct Security.SecKey",
            "SecItemCopyMatching(query, &item)",
            "let query = [kSecClass: kSecClassGenericPassword]",
            "import SQLCipher",
            "import SQLite3",
            "sqlite3_open(path, &database)",
        )
        val others = listOf("import SwiftUI", "import Shared", "SecureField(title, text: field)")

        assertEquals(offenders, (offenders + others).filter { swiftDatabaseTools.containsMatchIn(it) })
    }

    @Test
    fun `a project file that embeds SQLCipher or links another SQLite is found, and a linker flag is not`() {
        val flag = "\"-framework\",\n\t\t\t\t\tSQLCipher,\n"
        val projects = mapOf(
            "linked" to flag,
            "embedded" to "$flag path = Frameworks/SQLCipher.xcframework;",
            "package" to "repositoryURL = \"https://github.com/sqlcipher/SQLCipher.swift\";",
            "system" to "$flag \"-lsqlite3\",",
        )

        assertEquals(listOf("embedded", "package", "system"), projectsThatDoMoreThanLink(projects))
    }

    @Test
    fun `a build file with the SQLite without encryption is found, and the tests on the computer are not`() {
        val hostTests = "getByName(\"androidHostTest\").dependencies {\n" +
            "    implementation(libs.androidx.sqlite.bundled.jvm)\n}\n"
        val offenders = mapOf(
            "core/database/build.gradle.kts" to
                "${hostTests}iosMain.dependencies { implementation(libs.androidx.sqlite.bundled) }",
            "data/design/build.gradle.kts" to "implementation(\"androidx.sqlite:sqlite-bundled:1.0.0\")",
            "build-logic/convention/src/main/kotlin/Planted.kt" to "findLibrary(\"androidx-sqlite-bundled-jvm\")",
        )
        val others = mapOf(
            "core/planted/build.gradle.kts" to hostTests,
            "data/settings/build.gradle.kts" to "implementation(libs.androidx.sqlite)",
        )

        assertEquals(offenders.keys.toList(), buildFilesWithBundledSqlite(offenders + others))
    }

    @Test
    fun `an alias that hides the SQLite without encryption is found`() {
        val clearAlias = "androidx-sqlite-bundled-jvm = { module = \"androidx.sqlite:sqlite-bundled-jvm\" }"
        val hiddenAlias = "plain-driver = { module = \"androidx.sqlite:sqlite-bundled\" }"
        val hiddenBundle = "database = [\"androidx-sqlite\", \"androidx-sqlite-bundled-jvm\"]"

        assertEquals(
            listOf(hiddenAlias, hiddenBundle),
            hiddenAliasesOfBundledSqlite(listOf(clearAlias, hiddenAlias, hiddenBundle).joinToString("\n")),
        )
    }

    private fun filesThatNameDatabaseTools(files: List<SourceFile>): List<String> = files
        .filter { databaseTools.containsMatchIn(it.text) && !it.path.startsWith(DATABASE_MODULE) }
        .map { it.path }

    private fun filesThatUseTheDatabaseModule(files: List<SourceFile>): List<String> = files
        .filter { databaseModule.containsMatchIn(it.text) }
        .map { it.path }
        .filterNot { it.startsWith(DATABASE_MODULE) || it.startsWith(DATA_MODULES) }

    private fun filesThatLog(place: Regex, files: List<SourceFile>): List<String> = files
        .filter { place.containsMatchIn(it.path) && logCall.containsMatchIn(it.text) }
        .map { it.path }

    private fun settingsOfTheKeychainItem(code: String): List<String> = keychainSetting
        .findAll(code.lines().filterNot { it.startsWith("import ") }.joinToString("\n"))
        .map { it.value }
        .toList()

    private fun projectsThatDoMoreThanLink(projects: Map<String, String>): List<String> =
        filesThatDoMoreThanLink("SQLCipher", databaseLibraryOfXcode, projects)

    private fun buildFilesWithBundledSqlite(files: Map<String, String>): List<String> =
        filesThatName(bundledSqlite, files.mapValues { (_, text) -> text.replace(dependenciesOfHostTests, "") })

    private fun hiddenAliasesOfBundledSqlite(catalog: String): List<String> = catalog.lines()
        .filter { bundledSqlite.containsMatchIn(it) && !bundledSqlite.containsMatchIn(it.substringBefore("=")) }

    private class SourceFile(val path: String, val text: String)
}
