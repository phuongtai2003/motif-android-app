package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import org.junit.Test

class IosProjectRulesTest {
    private val signingOrUnsafeConnection = Regex(
        "NSAppTransportSecurity|DEVELOPMENT_?TEAM|CODE_SIGN_IDENTITY|PROVISIONING_PROFILE",
        RegexOption.IGNORE_CASE,
    )

    @Test
    fun `the Xcode project names no team, no signing identity and no exception for unsafe connections`() {
        assertEquals(
            emptyList(),
            filesThatName(signingOrUnsafeConnection, readAll(xcodeProjects + infoPlists)),
            "This repository is public, and the app connects over https only. Take the team, the identity, the " +
                "profile or NSAppTransportSecurity out of the file. To sign a build, give the team to xcodebuild on " +
                "the command line.",
        )
    }

    @Test
    fun `a project file with a team and an Info plist with an exception are found`() {
        val offenders = mapOf(
            "iosApp/first.xcodeproj/project.pbxproj" to "DEVELOPMENT_TEAM = ABCDE12345;",
            "iosApp/second.xcodeproj/project.pbxproj" to "TargetAttributes = { DevelopmentTeam = ABCDE12345; };",
            "iosApp/third.xcodeproj/project.pbxproj" to "\"CODE_SIGN_IDENTITY[sdk=iphoneos*]\" = \"iPhone Developer\";",
            "iosApp/fourth.xcodeproj/project.pbxproj" to "PROVISIONING_PROFILE_SPECIFIER = Planted;",
            "iosApp/iosApp/Info.plist" to "<key>NSAppTransportSecurity</key>",
        )
        val others = mapOf(
            "iosApp/iosApp.xcodeproj/project.pbxproj" to "CODE_SIGN_STYLE = Automatic;",
            "iosApp/widget/Info.plist" to "<key>CFBundleDisplayName</key>",
        )

        assertEquals(offenders.keys.toList(), filesThatName(signingOrUnsafeConnection, offenders + others))
    }
}
