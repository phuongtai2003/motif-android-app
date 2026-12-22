package dev.taiphuong.motif.domain.design

data class TokenWording(val unit: String, val phrases: List<TokenPhrase>)

data class TokenPhrase(val text: String, val max: Int? = null, val option: String? = null)
