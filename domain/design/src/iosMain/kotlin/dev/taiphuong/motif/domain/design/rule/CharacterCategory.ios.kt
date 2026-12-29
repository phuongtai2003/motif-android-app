package dev.taiphuong.motif.domain.design.rule

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.Foundation.NSNotFound
import platform.Foundation.NSRegularExpressionSearch
import platform.Foundation.NSString
import platform.Foundation.create
import platform.Foundation.rangeOfString

internal actual fun categoryOf(wholeCharacter: String): CharCategory =
    wholeCharacter.singleOrNull()?.category
        ?: CharCategory.entries.first { category -> wholeCharacter.isOfCategory(category) }

@OptIn(BetaInteropApi::class, ExperimentalForeignApi::class)
private fun String.isOfCategory(category: CharCategory): Boolean = NSString.create(string = this)
    .rangeOfString("\\p{${category.code}}", options = NSRegularExpressionSearch)
    .useContents { location.toLong() != NSNotFound }
