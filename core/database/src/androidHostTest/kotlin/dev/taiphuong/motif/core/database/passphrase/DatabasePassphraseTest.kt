package dev.taiphuong.motif.core.database.passphrase

import java.io.File
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DatabasePassphraseTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val cipher = FakePassphraseCipher()

    @Test
    fun `the first read makes a passphrase of 32 bytes and a file`() {
        val folder = temporaryFolder.newFolder()

        val passphrase = passphraseIn(folder).readOrCreate()

        assertEquals(32, passphrase?.size)
        assertEquals(listOf("database-passphrase"), folder.list()?.toList())
    }

    @Test
    fun `a second read gives the same bytes`() {
        val folder = temporaryFolder.newFolder()
        val first = assertNotNull(passphraseIn(folder).readOrCreate())

        val second = passphraseIn(folder).readOrCreate()

        assertContentEquals(first, second)
    }

    @Test
    fun `the file does not hold the plain bytes`() {
        val folder = temporaryFolder.newFolder()

        val passphrase = assertNotNull(passphraseIn(folder).readOrCreate())

        assertFalse(passphrase.toHexString() in passphraseFile(folder).readBytes().toHexString())
    }

    @Test
    fun `two stores have different passphrases`() {
        val first = assertNotNull(passphraseIn(temporaryFolder.newFolder()).readOrCreate())
        val second = assertNotNull(passphraseIn(temporaryFolder.newFolder()).readOrCreate())

        assertFalse(first.contentEquals(second))
    }

    @Test
    fun `a damaged file gives no passphrase and stays as it is`() {
        val folder = temporaryFolder.newFolder()
        passphraseIn(folder).readOrCreate()
        val damaged = passphraseFile(folder).readBytes().also { it[it.lastIndex]++ }
        passphraseFile(folder).writeBytes(damaged)

        assertNull(passphraseIn(folder).readOrCreate())
        assertContentEquals(damaged, passphraseFile(folder).readBytes())
    }

    @Test
    fun `a file that is cut short gives no passphrase and stays as it is`() {
        val folder = temporaryFolder.newFolder()
        val cutShort = byteArrayOf(1, 2, 3)
        passphraseFile(folder).writeBytes(cutShort)

        assertNull(passphraseIn(folder).readOrCreate())
        assertContentEquals(cutShort, passphraseFile(folder).readBytes())
    }

    @Test
    fun `two reads unseal the passphrase once`() {
        val folder = temporaryFolder.newFolder()
        passphraseIn(folder).readOrCreate()
        val passphrase = passphraseIn(folder)

        passphrase.read()
        passphrase.read()

        assertEquals(1, cipher.unsealCount)
    }

    @Test
    fun `a deleted passphrase is not given again`() {
        val passphrase = passphraseIn(temporaryFolder.newFolder())
        passphrase.readOrCreate()

        passphrase.delete()

        assertNull(passphrase.read())
    }

    @Test
    fun `a read without a file gives nothing and writes no file`() {
        val folder = temporaryFolder.newFolder()

        assertNull(passphraseIn(folder).read())
        assertEquals(emptyList(), folder.list()?.toList())
    }

    @Test
    fun `a broken Keystore gives no passphrase`() {
        cipher.keystoreIsBroken = true

        assertNull(passphraseIn(temporaryFolder.newFolder()).readOrCreate())
    }

    private fun passphraseIn(folder: File) = DatabasePassphrase({ folder }, cipher)

    private fun passphraseFile(folder: File) = folder.resolve("database-passphrase")
}
