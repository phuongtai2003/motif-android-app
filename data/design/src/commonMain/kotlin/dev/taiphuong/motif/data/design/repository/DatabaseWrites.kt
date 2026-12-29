package dev.taiphuong.motif.data.design.repository

import androidx.sqlite.SQLiteException

internal inline fun <Result> writeOr(failed: Result, write: () -> Result): Result = try {
    write()
} catch (_: SQLiteException) {
    failed
}
