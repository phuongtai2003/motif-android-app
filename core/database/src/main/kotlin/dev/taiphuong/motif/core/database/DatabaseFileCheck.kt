package dev.taiphuong.motif.core.database

import android.database.sqlite.SQLiteException
import java.io.File

internal fun interface DatabaseFileCheck {
    fun canRead(file: File, passphrase: ByteArray): Boolean
}

internal class CipherFileCheck : DatabaseFileCheck {
    override fun canRead(file: File, passphrase: ByteArray): Boolean = try {
        EncryptedDriver { passphrase }.open(file.path).use { connection ->
            connection.prepare("SELECT COUNT(*) FROM sqlite_master").use { it.step() }
        }
    } catch (_: SQLiteException) {
        false
    }
}
