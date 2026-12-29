package dev.taiphuong.motif.core.database.gate

import androidx.sqlite.SQLiteDriver
import androidx.sqlite.SQLiteException
import okio.Path

internal fun interface DatabaseFileCheck {
    fun canRead(file: Path, passphrase: ByteArray): Boolean
}

internal class CipherFileCheck(
    private val newDriver: (passphrase: () -> ByteArray?) -> SQLiteDriver,
) : DatabaseFileCheck {
    override fun canRead(file: Path, passphrase: ByteArray): Boolean = try {
        newDriver { passphrase }.open(file.toString()).use { connection ->
            connection.prepare("SELECT COUNT(*) FROM sqlite_master").use { it.step() }
        }
    } catch (_: SQLiteException) {
        false
    }
}
