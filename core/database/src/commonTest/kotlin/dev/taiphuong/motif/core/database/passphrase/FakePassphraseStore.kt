package dev.taiphuong.motif.core.database.passphrase

internal class FakePassphraseStore : PassphraseStore {
    var stored: ByteArray? = null

    override fun exists(): Boolean = stored != null

    override fun read(): ByteArray? = stored

    override fun readOrCreate(): ByteArray? = stored ?: ByteArray(32) { it.toByte() }.also { stored = it }

    override fun delete() {
        stored = null
    }
}
