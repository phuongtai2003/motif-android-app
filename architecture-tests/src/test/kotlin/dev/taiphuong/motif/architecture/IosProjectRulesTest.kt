package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import org.junit.Test

class IosProjectRulesTest {
    private val signingOrUnsafeConnection = Regex(
        """NSAppTransportSecurity|get-task-allow|DEVELOPMENT_?TEAM|\bteam-?ID(entifier)?\b|CODE_SIGN_IDENTITY""" +
            """|signingCertificate|PROVISIONING_?PROFILE""",
        RegexOption.IGNORE_CASE,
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
}
