package dev.taiphuong.motif.core.database.passphrase

internal interface PassphraseStore {
    fun exists(): Boolean
    fun read(): ByteArray?
    fun readOrCreate(): ByteArray?
    fun delete()
}
