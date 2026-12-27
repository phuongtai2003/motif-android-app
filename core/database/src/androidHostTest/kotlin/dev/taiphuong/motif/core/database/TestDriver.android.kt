package dev.taiphuong.motif.core.database

import androidx.sqlite.SQLiteDriver
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

internal actual fun testDriver(): SQLiteDriver = BundledSQLiteDriver()
