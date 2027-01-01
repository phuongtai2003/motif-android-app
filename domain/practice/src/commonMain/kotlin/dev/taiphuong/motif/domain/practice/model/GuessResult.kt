package dev.taiphuong.motif.domain.practice.model

import dev.taiphuong.motif.domain.design.prompt.PromptDetail

data class GuessResult(val found: List<PromptDetail>, val missed: List<PromptDetail>)

data class CheckedGuess(val result: GuessResult, val past: PastGuesses?, val isStored: Boolean)
