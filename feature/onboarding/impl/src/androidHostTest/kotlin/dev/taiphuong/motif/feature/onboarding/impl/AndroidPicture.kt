package dev.taiphuong.motif.feature.onboarding.impl

import org.robolectric.RuntimeEnvironment

internal fun PictureLook.applyToPhone() {
    RuntimeEnvironment.setQualifiers("w${widthDp}dp-h${heightDp}dp-xhdpi")
    RuntimeEnvironment.setFontScale(fontScale)
}

internal fun picturePath(name: String): String = "src/screenshots/androidHostTest/$name.png"
