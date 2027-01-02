package dev.taiphuong.motif.architecture

import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

class IosProjectRulesTest {
    private val signingOrUnsafeConnection = Regex(
        """NSAppTransportSecurity|get-task-allow|DEVELOPMENT_?TEAM|\bteam-?ID(entifier)?\b|CODE_SIGN_IDENTITY""" +
            """|signingCertificate|PROVISIONING_?PROFILE""",
        RegexOption.IGNORE_CASE,
    )
    private val propertyListKey = Regex("""<key>\s*([^<]*?)\s*</key>""")
    private val propertyListText = Regex("""<string>\s*([^<]*?)\s*</string>""")
    private val nameOfNightlyTask = Regex("""\bconst val NIGHTLY_TASK = "([^"]+)"""")
    private val nameOfIconSet = Regex(""""(AppIcon-\w+)"""")
    private val iconSetting = Regex("""ASSETCATALOG_COMPILER_APPICON_NAME = """)
    private val alternateIconSetting = Regex("""ASSETCATALOG_COMPILER_ALTERNATE_APPICON_NAMES = "([^"]*)";""")
    private val startAddress =
        Regex("""\b(onOpenURL|onContinueUserActivity|openURLContexts|NSUserActivity|widgetURL)\b|\bopen url\b""")
    private val searchOrShortcut = Regex(
        """\b(CoreSpotlight|CSSearchable\w*|IndexedEntity|AppShortcutsProvider|IntentDonationManager""" +
            """|INInteraction|AssistantIntent|AssistantEntity|donate)\b""",
    )

    @Test
    fun `the Xcode project names no team, no signing identity and no exception for unsafe connections`() {
        assertEquals(
            emptyList(),
            filesThatName(signingOrUnsafeConnection, readAll(xcodeProjects + xcodeSettings)),
            "This repository is public, and the app connects over https only. Take the team, the identity, the " +
                "profile, get-task-allow or NSAppTransportSecurity out of the file. To sign a build, give the team " +
                "to xcodebuild on the command line.",
        )
    }

    @Test
    fun `a project file or a settings file with a team, an identity, a profile or an exception is found`() {
        val offenders = mapOf(
            "iosApp/first.xcodeproj/project.pbxproj" to "DEVELOPMENT_TEAM = ABCDE12345;",
            "iosApp/second.xcodeproj/project.pbxproj" to "TargetAttributes = { DevelopmentTeam = ABCDE12345; };",
            "iosApp/third.xcodeproj/project.pbxproj" to "\"CODE_SIGN_IDENTITY[sdk=iphoneos*]\" = \"iPhone Developer\";",
            "iosApp/fourth.xcodeproj/project.pbxproj" to "PROVISIONING_PROFILE_SPECIFIER = Planted;",
            "iosApp/iosApp/Info.plist" to "<key>NSAppTransportSecurity</key>",
            "iosApp/Signing.xcconfig" to "DEVELOPMENT_TEAM = ABCDE12345",
            "iosApp/iosApp/first.entitlements" to "<key>com.apple.developer.team-identifier</key>",
            "iosApp/iosApp/second.entitlements" to "<key>get-task-allow</key>",
            "iosApp/firstExport.plist" to "<key>teamID</key>",
            "iosApp/secondExport.plist" to "<key>signingCertificate</key>",
            "iosApp/thirdExport.plist" to "<key>provisioningProfiles</key>",
        )
        val others = mapOf(
            "iosApp/iosApp.xcodeproj/project.pbxproj" to "CODE_SIGN_STYLE = Automatic;",
            "iosApp/widget/Info.plist" to "<key>CFBundleDisplayName</key>",
            "iosApp/iosApp/iosApp.entitlements" to "<string>$(AppIdentifierPrefix)dev.taiphuong.motif</string>",
        )

        assertEquals(offenders.keys.toList(), filesThatName(signingOrUnsafeConnection, offenders + others))
    }

    @Test
    fun `the property lists of the iOS app hold only their expected keys and no address type`() {
        assertEquals(
            mapOf(
                "iosApp/Info.plist" to listOf(
                    "CADisableMinimumFrameDurationOnPhone",
                    "UIBackgroundModes",
                    "BGTaskSchedulerPermittedIdentifiers",
                ),
                "iosApp/MotifWidget/Info.plist" to listOf(
                    "NSExtension",
                    "NSExtensionPointIdentifier",
                ),
            ),
            propertyListKeys(readAll(xcodeSettings)),
            "Compose needs the first key of Info.plist, the nightly job the other two, the widget extension its " +
                "extension point, and Xcode makes the rest. An address type (CFBundleURLTypes) would let another " +
                "app open a screen of this one.",
        )
    }

    @Test
    fun `the property lists name only the nightly job and the widget extension point`() {
        val nightlyTask = readAll(productionCodeFiles).values.firstNotNullOf(nameOfNightlyTask::find).groupValues[1]

        assertEquals(
            mapOf(
                "iosApp/Info.plist" to listOf("processing", nightlyTask),
                "iosApp/MotifWidget/Info.plist" to listOf("com.apple.widgetkit-extension"),
            ),
            propertyListTexts(readAll(xcodeSettings)),
            "iOS never starts a job whose name is not in Info.plist, and the extension needs only the WidgetKit " +
                "extension point.",
        )
    }

    @Test
    fun `the only entitlement of the iOS app is the widget App Group`() {
        val settings = readAll(xcodeSettings)

        assertEquals(
            mapOf("iosApp/Motif.entitlements" to listOf("com.apple.security.application-groups")),
            entitlementKeys(settings),
            "Only the App Group entitlement is approved for sharing widgets/ between Motif and MotifWidget.",
        )
        assertEquals(
            mapOf("iosApp/Motif.entitlements" to listOf("group.dev.taiphuong.motif")),
            entitlementTexts(settings),
            "Only group.dev.taiphuong.motif may be listed in Motif.entitlements.",
        )
    }

    @Test
    fun `another entitlement, another App Group or a second entitlements file is found`() {
        val files = mapOf(
            "iosApp/Motif.entitlements" to
                "<key>com.apple.security.application-groups</key><string>group.dev.taiphuong.other</string>" +
                "<key>aps-environment</key><string>development</string>",
            "iosApp/Extra.entitlements" to
                "<key>com.apple.developer.icloud-services</key><string>CloudKit</string>",
            "iosApp/Info.plist" to "<key>UIBackgroundModes</key><string>processing</string>",
        )

        assertEquals(
            mapOf(
                "iosApp/Motif.entitlements" to listOf("com.apple.security.application-groups", "aps-environment"),
                "iosApp/Extra.entitlements" to listOf("com.apple.developer.icloud-services"),
            ),
            entitlementKeys(files),
        )
        assertEquals(
            mapOf(
                "iosApp/Motif.entitlements" to listOf("group.dev.taiphuong.other", "development"),
                "iosApp/Extra.entitlements" to listOf("CloudKit"),
            ),
            entitlementTexts(files),
        )
    }

    @Test
    fun `another job and another background mode in a property list are found`() {
        val files = mapOf("iosApp/Info.plist" to "<string>audio</string>\n<string>dev.taiphuong.motif.other</string>")

        assertEquals(
            mapOf("iosApp/Info.plist" to listOf("audio", "dev.taiphuong.motif.other")),
            propertyListTexts(files),
        )
    }

    @Test
    fun `an address type in a property list is found`() {
        val files = mapOf(
            "iosApp/Info.plist" to "<dict>\n\t<key>CFBundleURLTypes</key>\n\t<array/>\n</dict>",
            "iosApp/Signing.xcconfig" to "SWIFT_VERSION = 5.0",
        )

        assertEquals(mapOf("iosApp/Info.plist" to listOf("CFBundleURLTypes")), propertyListKeys(files))
    }

    @Test
    fun `each app icon that the iOS app asks for has its set and both settings of the project name it`() {
        val askedFor = iconSetsThatTheAppAsksFor()

        assertTrue(askedFor.isNotEmpty())
        assertEquals(
            emptyList(),
            iconSetsNotReady(askedFor, readAll(xcodeProjects).values.single()),
            "iOS shows only an icon that is in the app. Add the set to Assets.xcassets, and its name to " +
                "ASSETCATALOG_COMPILER_ALTERNATE_APPICON_NAMES in both settings of the Xcode project.",
        )
    }

    @Test
    fun `an icon with no set and one that a setting of the project leaves out are found`() {
        val project = """
            ASSETCATALOG_COMPILER_APPICON_NAME = AppIcon;
            ASSETCATALOG_COMPILER_ALTERNATE_APPICON_NAMES = "AppIcon-Bubblegum AppIcon-Planted AppIcon-Blueberry";
            ASSETCATALOG_COMPILER_APPICON_NAME = AppIcon;
            ASSETCATALOG_COMPILER_ALTERNATE_APPICON_NAMES = "AppIcon-Bubblegum AppIcon-Planted";
        """
        val names = listOf("AppIcon-Bubblegum", "AppIcon-Planted", "AppIcon-Blueberry")

        assertEquals(listOf("AppIcon-Planted", "AppIcon-Blueberry"), iconSetsNotReady(names, project))
    }

    @Test
    fun `no Swift file takes a start address`() {
        assertEquals(
            emptyList(),
            filesThatName(startAddress, readAll(swiftFiles)),
            "An address from outside could open a screen with a made-up id. The app always starts with its first " +
                "screen.",
        )
    }

    @Test
    fun `every way to take a start address in Swift is found, and other Swift code is not`() {
        val offenders = mapOf(
            "First.swift" to "MotifView().onOpenURL { url in open(url) }",
            "Second.swift" to "MotifView().onContinueUserActivity(NSUserActivityTypeBrowsingWeb) { _ in }",
            "Third.swift" to "func scene(_ scene: UIScene, openURLContexts contexts: Set<UIOpenURLContext>) {}",
            "Fourth.swift" to "func application(_ app: UIApplication, open url: URL) -> Bool { true }",
            "Fifth.swift" to "func scene(_ scene: UIScene, continue activity: NSUserActivity) {}",
            "Sixth.swift" to "WidgetContentView(entry: entry).widgetURL(address)",
        )
        val others = mapOf("MotifApp.swift" to "WindowGroup { MotifView().ignoresSafeArea() }")

        assertEquals(offenders.keys.toList(), filesThatName(startAddress, offenders + others))
    }

    @Test
    fun `no Swift file gives designs to Spotlight, Siri or Shortcuts`() {
        assertEquals(
            emptyList(),
            filesThatName(searchOrShortcut, readAll(swiftFiles)),
            "The title of a design can hold the user's words. Only \"Edit Widget\" lists designs.",
        )
    }

    @Test
    fun `every way to give designs to Spotlight, Siri or Shortcuts is found, and other Swift code is not`() {
        val offenders = mapOf(
            "First.swift" to "import CoreSpotlight",
            "Second.swift" to "CSSearchableIndex.default().indexAppEntities(designs)",
            "Third.swift" to "extension Design: IndexedEntity {}",
            "Fourth.swift" to "struct Shortcuts: AppShortcutsProvider {}",
            "Fifth.swift" to "try await IntentDonationManager.shared.donate(intent: PickDesign())",
            "Sixth.swift" to "INInteraction(intent: intent, response: nil)",
            "Seventh.swift" to "@AssistantIntent(schema: .photos.search)",
            "Eighth.swift" to "@AssistantEntity(schema: .photos.asset)",
            "Ninth.swift" to "PickDesign().donate()",
        )
        val others = mapOf("Design.swift" to "struct PickDesign: WidgetConfigurationIntent {}")

        assertEquals(offenders.keys.toList(), filesThatName(searchOrShortcut, offenders + others))
    }

    private fun iconSetsThatTheAppAsksFor() = readAll(productionCodeFiles).values
        .flatMap { text -> nameOfIconSet.findAll(text).map { it.groupValues[1] }.toList() }

    private fun iconSetsNotReady(names: List<String>, project: String): List<String> {
        val settings = iconSetting.findAll(project).count()
        val namedInSettings = alternateIconSetting.findAll(project).map { it.groupValues[1].split(" ") }.toList()
        return names.filterNot { name -> hasIconSet(name) && namedInSettings.count { name in it } == settings }
    }

    private fun hasIconSet(name: String): Boolean {
        val set = File(projectRoot, "iosApp/iosApp/Assets.xcassets/$name.appiconset")
        return File(set, "Contents.json").isFile && File(set, "AppIcon.png").isFile
    }

    private fun propertyListKeys(files: Map<String, String>) = valuesInFiles(".plist", files, propertyListKey)

    private fun propertyListTexts(files: Map<String, String>) = valuesInFiles(".plist", files, propertyListText)

    private fun entitlementKeys(files: Map<String, String>) = valuesInFiles(".entitlements", files, propertyListKey)

    private fun entitlementTexts(files: Map<String, String>) = valuesInFiles(".entitlements", files, propertyListText)

    private fun valuesInFiles(extension: String, files: Map<String, String>, value: Regex): Map<String, List<String>> =
        files
            .filterKeys { it.endsWith(extension) }
            .mapValues { (_, text) -> value.findAll(text).map { it.groupValues[1] }.toList() }
}
