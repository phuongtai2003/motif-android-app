package dev.taiphuong.motif.core.database.passphrase

import java.io.EOFException
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.GeneralSecurityException
import java.security.KeyStoreException
import java.security.ProviderException
import java.security.SecureRandom

private const val FILE_NAME = "database-passphrase"
private const val UNFINISHED_FILE_ENDING = ".part"
private const val PASSPHRASE_BYTES = 32
private const val IV_BYTES = 12

internal class DatabasePassphrase(
    private val folder: () -> File,
    private val cipher: PassphraseCipher,
) : PassphraseStore {
    private var keptPassphrase: ByteArray? = null

    override fun exists(): Boolean = file().exists()

    @Synchronized
    override fun read(): ByteArray? = keptPassphrase ?: keep { if (exists()) unsealFile() else null }

    @Synchronized
    override fun readOrCreate(): ByteArray? = if (exists()) read() else keep { create() }

    @Synchronized
    override fun delete() {
        keptPassphrase = null
        file().delete()
        deleteKeyIfPossible()
    }

    private fun keep(source: () -> ByteArray?): ByteArray? {
        keptPassphrase = nullWhenUnreadable(source)
        return keptPassphrase
    }

    private fun nullWhenUnreadable(source: () -> ByteArray?): ByteArray? = try {
        source()
    } catch (_: GeneralSecurityException) {
        null
    } catch (_: ProviderException) {
        null
    } catch (_: IOException) {
        null
    }

    private fun deleteKeyIfPossible() = try {
        cipher.deleteKey()
    } catch (_: KeyStoreException) {
    }

    private fun unsealFile(): ByteArray {
        val stored = file().readBytes()
        if (stored.size <= IV_BYTES) throw EOFException("The passphrase file is too short")
        return cipher.unseal(
            SealedPassphrase(
                iv = stored.copyOfRange(0, IV_BYTES),
                bytes = stored.copyOfRange(IV_BYTES, stored.size),
            ),
        )
    }

    private fun create(): ByteArray {
        val passphrase = ByteArray(PASSPHRASE_BYTES).also { SecureRandom().nextBytes(it) }
        save(cipher.seal(passphrase))
        return passphrase
    }

    private fun save(sealed: SealedPassphrase) {
        val unfinishedFile = folder().resolve(FILE_NAME + UNFINISHED_FILE_ENDING)
        FileOutputStream(unfinishedFile).use {
            it.write(sealed.iv + sealed.bytes)
            it.fd.sync()
        }
        Files.move(unfinishedFile.toPath(), file().toPath(), StandardCopyOption.ATOMIC_MOVE)
    }

    private fun file(): File = folder().resolve(FILE_NAME)
}
