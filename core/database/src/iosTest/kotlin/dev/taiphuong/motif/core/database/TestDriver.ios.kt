package dev.taiphuong.motif.core.database

import androidx.sqlite.SQLiteDriver

internal actual fun testDriver(): SQLiteDriver = EncryptedDriver { ByteArray(32) { it.toByte() } }
