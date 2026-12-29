package dev.taiphuong.motif.core.database.passphrase

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.security.keystore.StrongBoxUnavailableException
import java.security.KeyStore
import java.security.UnrecoverableKeyException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val KEYSTORE = "AndroidKeyStore"
private const val KEY_ALIAS = "motif-database-key"
private const val KEY_BITS = 256
private const val TAG_BITS = 128
private const val TRANSFORMATION = "AES/GCM/NoPadding"

internal class KeystorePassphraseCipher : PassphraseCipher {
    override fun seal(passphrase: ByteArray): SealedPassphrase {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, createKey())
        return SealedPassphrase(iv = cipher.iv, bytes = cipher.doFinal(passphrase))
    }

    override fun unseal(sealed: SealedPassphrase): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, storedKey(), GCMParameterSpec(TAG_BITS, sealed.iv))
        return cipher.doFinal(sealed.bytes)
    }

    override fun deleteKey() = keyStore().deleteEntry(KEY_ALIAS)

    private fun storedKey(): SecretKey = keyStore().getKey(KEY_ALIAS, null) as SecretKey?
        ?: throw UnrecoverableKeyException("The key of the database is gone")

    private fun createKey(): SecretKey = try {
        generateKey(keySpec().setIsStrongBoxBacked(true))
    } catch (_: StrongBoxUnavailableException) {
        generateKey(keySpec())
    }

    private fun generateKey(spec: KeyGenParameterSpec.Builder): SecretKey {
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(spec.build())
        return generator.generateKey()
    }

    private fun keySpec() = KeyGenParameterSpec
        .Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
        .setKeySize(KEY_BITS)

    private fun keyStore(): KeyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
}
