package dev.taiphuong.motif.core.database.passphrase

internal interface PassphraseCipher {
    fun seal(passphrase: ByteArray): SealedPassphrase
    fun unseal(sealed: SealedPassphrase): ByteArray
    fun deleteKey()
}

internal class SealedPassphrase(val iv: ByteArray, val bytes: ByteArray)
