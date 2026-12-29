package dev.taiphuong.motif.core.database.passphrase

import java.security.KeyStoreException
import java.security.ProviderException
import java.security.SecureRandom
import javax.crypto.AEADBadTagException
import kotlin.experimental.xor

private const val IV_BYTES = 12
private const val MASK: Byte = 0x5A

internal class FakePassphraseCipher : PassphraseCipher {
    var hasKey = false
        private set
    var unsealCount = 0
        private set
    var keystoreIsBroken = false
    var keyCanBeDeleted = true

    override fun seal(passphrase: ByteArray): SealedPassphrase {
        if (keystoreIsBroken) throw ProviderException()
        hasKey = true
        val iv = ByteArray(IV_BYTES).also { SecureRandom().nextBytes(it) }
        return SealedPassphrase(iv, masked(passphrase) + checksum(passphrase))
    }

    override fun unseal(sealed: SealedPassphrase): ByteArray {
        unsealCount++
        if (keystoreIsBroken) throw ProviderException()
        val passphrase = masked(sealed.bytes.copyOf(sealed.bytes.size - 1))
        if (!hasKey || sealed.bytes.last() != checksum(passphrase)) throw AEADBadTagException()
        return passphrase
    }

    override fun deleteKey() {
        if (!keyCanBeDeleted) throw KeyStoreException()
        hasKey = false
    }

    private fun masked(bytes: ByteArray) = bytes.map { it xor MASK }.toByteArray()

    private fun checksum(bytes: ByteArray): Byte = bytes.sum().toByte()
}
