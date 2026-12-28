package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

private const val ANDROID_FOLDER = "/src/screenshots/androidHostTest/"
private const val IOS_FOLDER = "/src/screenshots/iosSimulatorArm64/"

class PictureRulesTest {
    private val reasonsWithoutIosPicture = mapOf(
        "feature/library/impl$ANDROID_FOLDER" to
            "The iOS pictures of Library are drawn in step 16 of part 6 of Milestone 5.",
        "shared${ANDROID_FOLDER}dev.taiphuong.motif.shared.MotifNavigationScreenshotTest." to
            "The iOS pictures of the bar and the rail are drawn in step 17 of part 6 of Milestone 5.",
        "shared${ANDROID_FOLDER}dev.taiphuong.motif.shared.PaneShellScreenshotTest." to
            "The iOS pictures of the panes are drawn in step 17 of part 6 of Milestone 5.",
    )

    @Test
    fun `each Android picture of a shared module has an iOS picture of the same name`() {
        assertTrue(
            sharedModulePictures.any { ANDROID_FOLDER in it },
            "This rule found no Android picture. When the folder was renamed, change its name in this rule.",
        )
        assertEquals(
            emptyList(),
            androidPicturesWithoutIosPicture(sharedModulePictures, reasonsWithoutIosPicture.keys),
            "Draw the picture in src/iosTest too, with iosPicture, and record it with " +
                "recordRoborazziIosSimulatorArm64. When iOS can't draw it, name it in reasonsWithoutIosPicture.",
        )
    }

    @Test
    fun `each reason belongs to an Android picture without an iOS picture`() {
        val withoutIosPicture = androidPicturesWithoutIosPicture(sharedModulePictures, emptySet())
        assertEquals(
            emptyList(),
            reasonsWithoutIosPicture.keys.filter { place -> withoutIosPicture.none { it.startsWith(place) } },
            "All these pictures have an iOS picture now, or are gone. Delete the reason.",
        )
    }

    @Test
    fun `an Android picture without an iOS picture is found and one with a reason is not`() {
        val pictures = setOf(
            "core/ui${ANDROID_FOLDER}both.png",
            "core/ui${IOS_FOLDER}both.png",
            "core/ui${ANDROID_FOLDER}onlyAndroid.png",
            "core/ui${ANDROID_FOLDER}keyboard.png",
            "core/render${ANDROID_FOLDER}otherModule.png",
            "core/ui${IOS_FOLDER}otherModule.png",
        )
        assertEquals(
            listOf("core/ui${ANDROID_FOLDER}onlyAndroid.png", "core/render${ANDROID_FOLDER}otherModule.png"),
            androidPicturesWithoutIosPicture(pictures, setOf("core/ui${ANDROID_FOLDER}keyboard.png")),
        )
    }
}

private fun androidPicturesWithoutIosPicture(pictures: Set<String>, placesWithReason: Set<String>): List<String> =
    pictures.filter { ANDROID_FOLDER in it }
        .filterNot { it.replace(ANDROID_FOLDER, IOS_FOLDER) in pictures }
        .filterNot { picture -> placesWithReason.any(picture::startsWith) }
