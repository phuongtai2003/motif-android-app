package dev.taiphuong.motif.domain.practice.repository

sealed interface GuessWriteResult {
    data object Written : GuessWriteResult

    data object Failed : GuessWriteResult
}
