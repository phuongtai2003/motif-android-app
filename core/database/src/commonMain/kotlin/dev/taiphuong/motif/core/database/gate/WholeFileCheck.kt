package dev.taiphuong.motif.core.database.gate

import androidx.room3.useReaderConnection
import androidx.sqlite.SQLiteException
import dev.taiphuong.motif.core.database.MotifDatabase
import kotlinx.coroutines.CancellationException

private const val FIND_FIRST_DAMAGE = "PRAGMA quick_check(1)"
private const val NO_DAMAGE = "ok"

internal class WholeFileCheck(private val newDatabase: () -> MotifDatabase) : DatabaseFileCheck {
    override suspend fun canRead(): Boolean {
        val database = newDatabase()
        return try {
            database.useReaderConnection { connection ->
                connection.usePrepared(FIND_FIRST_DAMAGE) { result -> result.step() && result.getText(0) == NO_DAMAGE }
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: SQLiteException) {
            false
        } catch (_: IllegalStateException) {
            false
        } finally {
            database.close()
        }
    }
}
