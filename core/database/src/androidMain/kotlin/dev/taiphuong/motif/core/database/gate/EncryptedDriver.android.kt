package dev.taiphuong.motif.core.database.gate

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteDriver
import net.zetetic.database.sqlcipher.driver.SQLCipherDriver

private const val CIPHER_LIBRARY = "sqlcipher"

internal class EncryptedDriver(private val passphrase: () -> ByteArray?) : SQLiteDriver {
    override val hasConnectionPool: Boolean = true

    override fun open(fileName: String): SQLiteConnection {
        System.loadLibrary(CIPHER_LIBRARY)
        val key = checkNotNull(passphrase()) { "The passphrase of the database can't be read" }
        return SQLCipherDriver(rawKey(key), null, null).open(fileName)
    }

    private fun rawKey(key: ByteArray): ByteArray = "x'${key.toHexString()}'".toByteArray()
}
