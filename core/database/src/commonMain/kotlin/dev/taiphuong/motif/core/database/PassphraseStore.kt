package dev.taiphuong.motif.core.database

internal interface PassphraseStore {
    fun exists(): Boolean
    fun read(): ByteArray?
    fun readOrCreate(): ByteArray?
    fun delete()
}
