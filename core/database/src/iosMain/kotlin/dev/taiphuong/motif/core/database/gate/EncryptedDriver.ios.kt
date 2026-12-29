@file:OptIn(ExperimentalForeignApi::class)

package dev.taiphuong.motif.core.database.gate

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.SQLiteException
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.throwSQLiteException
import cnames.structs.sqlite3
import cnames.structs.sqlite3_stmt
import kotlinx.cinterop.CFunction
import kotlinx.cinterop.COpaquePointer
import kotlinx.cinterop.CPointer
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.allocPointerTo
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.toCPointer
import kotlinx.cinterop.toKString
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import sqlcipher.SQLITE_DONE
import sqlcipher.SQLITE_ERROR
import sqlcipher.SQLITE_NULL
import sqlcipher.SQLITE_OK
import sqlcipher.SQLITE_OPEN_CREATE
import sqlcipher.SQLITE_OPEN_READWRITE
import sqlcipher.SQLITE_ROW
import sqlcipher.sqlite3_bind_blob
import sqlcipher.sqlite3_bind_double
import sqlcipher.sqlite3_bind_int64
import sqlcipher.sqlite3_bind_null
import sqlcipher.sqlite3_bind_text
import sqlcipher.sqlite3_bind_zeroblob
import sqlcipher.sqlite3_clear_bindings
import sqlcipher.sqlite3_close_v2
import sqlcipher.sqlite3_column_blob
import sqlcipher.sqlite3_column_bytes
import sqlcipher.sqlite3_column_count
import sqlcipher.sqlite3_column_double
import sqlcipher.sqlite3_column_int64
import sqlcipher.sqlite3_column_name
import sqlcipher.sqlite3_column_text
import sqlcipher.sqlite3_column_type
import sqlcipher.sqlite3_errmsg
import sqlcipher.sqlite3_finalize
import sqlcipher.sqlite3_get_autocommit
import sqlcipher.sqlite3_key
import sqlcipher.sqlite3_open_v2
import sqlcipher.sqlite3_prepare_v2
import sqlcipher.sqlite3_reset
import sqlcipher.sqlite3_step

private const val WHOLE_TEXT = -1
private const val TRANSIENT_VALUE = -1L

internal class EncryptedDriver(private val passphrase: () -> ByteArray?) : SQLiteDriver {
    override fun open(fileName: String): SQLiteConnection {
        val key = checkNotNull(passphrase()) { "The passphrase of the database can't be read" }
        val database = openDatabase(fileName)
        val connection = EncryptedConnection(database)
        try {
            useKey(database, key)
            checkCipher(connection)
        } catch (failure: SQLiteException) {
            connection.close()
            throw failure
        }
        return connection
    }

    private fun openDatabase(fileName: String): CPointer<sqlite3> = memScoped {
        val opened = allocPointerTo<sqlite3>()
        val code = sqlite3_open_v2(fileName, opened.ptr, SQLITE_OPEN_READWRITE or SQLITE_OPEN_CREATE, null)
        val database = opened.value
        if (code != SQLITE_OK || database == null) {
            val message = errorMessage(database)
            sqlite3_close_v2(database)
            throwSQLiteException(code, message)
        }
        database
    }

    private fun useKey(database: CPointer<sqlite3>, key: ByteArray) {
        val rawKey = "x'${key.toHexString()}'".encodeToByteArray()
        val code = rawKey.usePinned { sqlite3_key(database, it.addressOf(0), rawKey.size) }
        if (code != SQLITE_OK) throwSQLiteException(code, "The database takes no key")
    }

    private fun checkCipher(connection: SQLiteConnection) {
        val isCipher = connection.prepare("PRAGMA cipher_version").use { it.step() }
        if (!isCipher) throwSQLiteException(SQLITE_ERROR, "The linked library is not SQLCipher")
    }
}

private class EncryptedConnection(private val database: CPointer<sqlite3>) : SQLiteConnection {
    private var isClosed = false

    override fun inTransaction(): Boolean = sqlite3_get_autocommit(database) == 0

    override fun prepare(sql: String): SQLiteStatement = memScoped {
        val prepared = allocPointerTo<sqlite3_stmt>()
        val code = sqlite3_prepare_v2(database, sql, WHOLE_TEXT, prepared.ptr, null)
        val statement = prepared.value
        if (code != SQLITE_OK || statement == null) throwSQLiteException(code, errorMessage(database))
        EncryptedStatement(database, statement)
    }

    override fun close() {
        if (isClosed) return
        isClosed = true
        sqlite3_close_v2(database)
    }
}

private class EncryptedStatement(
    private val database: CPointer<sqlite3>,
    private val statement: CPointer<sqlite3_stmt>,
) : SQLiteStatement {
    private val copyTheValue = TRANSIENT_VALUE.toCPointer<CFunction<(COpaquePointer?) -> Unit>>()
    private var isClosed = false

    override fun bindBlob(index: Int, value: ByteArray) = check(
        if (value.isEmpty()) {
            sqlite3_bind_zeroblob(statement, index, 0)
        } else {
            value.usePinned { sqlite3_bind_blob(statement, index, it.addressOf(0), value.size, copyTheValue) }
        },
    )

    override fun bindDouble(index: Int, value: Double) = check(sqlite3_bind_double(statement, index, value))

    override fun bindLong(index: Int, value: Long) = check(sqlite3_bind_int64(statement, index, value))

    override fun bindText(index: Int, value: String) =
        check(sqlite3_bind_text(statement, index, value, value.encodeToByteArray().size, copyTheValue))

    override fun bindNull(index: Int) = check(sqlite3_bind_null(statement, index))

    override fun getBlob(index: Int): ByteArray {
        val value = sqlite3_column_blob(statement, index)
        return value?.readBytes(sqlite3_column_bytes(statement, index)) ?: ByteArray(0)
    }

    override fun getDouble(index: Int): Double = sqlite3_column_double(statement, index)

    override fun getLong(index: Int): Long = sqlite3_column_int64(statement, index)

    override fun getText(index: Int): String {
        val value = sqlite3_column_text(statement, index)
        return value?.readBytes(sqlite3_column_bytes(statement, index))?.decodeToString().orEmpty()
    }

    override fun isNull(index: Int): Boolean = getColumnType(index) == SQLITE_NULL

    override fun getColumnCount(): Int = sqlite3_column_count(statement)

    override fun getColumnName(index: Int): String = sqlite3_column_name(statement, index)?.toKString().orEmpty()

    override fun getColumnType(index: Int): Int = sqlite3_column_type(statement, index)

    override fun step(): Boolean = when (val code = sqlite3_step(statement)) {
        SQLITE_ROW -> true
        SQLITE_DONE -> false
        else -> throwSQLiteException(code, errorMessage(database))
    }

    override fun reset() = check(sqlite3_reset(statement))

    override fun clearBindings() = check(sqlite3_clear_bindings(statement))

    override fun close() {
        if (isClosed) return
        isClosed = true
        sqlite3_finalize(statement)
    }

    private fun check(code: Int) {
        if (code != SQLITE_OK) throwSQLiteException(code, errorMessage(database))
    }
}

private fun errorMessage(database: CPointer<sqlite3>?): String? = sqlite3_errmsg(database)?.toKString()
