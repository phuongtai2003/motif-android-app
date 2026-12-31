package dev.taiphuong.motif.core.database

import androidx.room3.migration.AutoMigrationSpec
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

private const val INSERT_MISSING_TAGS =
    "INSERT OR IGNORE INTO tag_weights (kind, tag, learned) " +
        "SELECT replace(kind, '_ANSWER', ''), tag, 0 FROM tag_weights " +
        "WHERE kind IN ('THEME_ANSWER', 'STYLE_ANSWER', 'TONE_ANSWER')"

private const val COPY_ANSWERS =
    "UPDATE tag_weights SET answered = coalesce(" +
        "(SELECT answer.learned FROM tag_weights AS answer " +
        "WHERE answer.kind = tag_weights.kind || '_ANSWER' AND answer.tag = tag_weights.tag), 0)"

private const val DELETE_ROWS_OF_ANSWERS = "DELETE FROM tag_weights WHERE kind LIKE '%!_ANSWER' ESCAPE '!'"

internal class AnswersToColumn : AutoMigrationSpec {
    override suspend fun onPostMigrate(connection: SQLiteConnection) {
        connection.execSQL(INSERT_MISSING_TAGS)
        connection.execSQL(COPY_ANSWERS)
        connection.execSQL(DELETE_ROWS_OF_ANSWERS)
    }
}
