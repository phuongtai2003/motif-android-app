package dev.taiphuong.motif.data.design

import android.database.SQLException

internal inline fun <Result> writeOr(failed: Result, write: () -> Result): Result = try {
    write()
} catch (_: SQLException) {
    failed
}
