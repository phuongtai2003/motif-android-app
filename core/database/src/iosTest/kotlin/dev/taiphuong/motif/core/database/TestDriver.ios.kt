package dev.taiphuong.motif.core.database

import androidx.sqlite.SQLiteDriver
import dev.taiphuong.motif.core.database.gate.EncryptedDriver

internal actual fun testDriver(): SQLiteDriver = EncryptedDriver { ByteArray(32) { it.toByte() } }
