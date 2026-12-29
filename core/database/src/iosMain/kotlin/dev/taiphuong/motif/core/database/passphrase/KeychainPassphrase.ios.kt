@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)

package dev.taiphuong.motif.core.database.passphrase

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import platform.CoreFoundation.CFDictionaryAddValue
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFDictionaryRef
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.CFStringRef
import platform.CoreFoundation.CFTypeRef
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.kCFBooleanFalse
import platform.CoreFoundation.kCFBooleanTrue
import platform.CoreFoundation.kCFTypeDictionaryKeyCallBacks
import platform.CoreFoundation.kCFTypeDictionaryValueCallBacks
import platform.Foundation.CFBridgingRelease
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.Foundation.NSLock
import platform.Foundation.create
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemDelete
import platform.Security.SecRandomCopyBytes
import platform.Security.errSecItemNotFound
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrService
import platform.Security.kSecAttrSynchronizable
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimit
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecRandomDefault
import platform.Security.kSecReturnData
import platform.Security.kSecValueData

private const val ACCOUNT = "database-passphrase"
private const val PASSPHRASE_BYTES = 32

internal class KeychainPassphrase(private val service: String) : PassphraseStore {
    private val lock = NSLock()
    private var keptPassphrase: ByteArray? = null

    override fun exists(): Boolean = readItem() != KeychainRead.Missing

    override fun read(): ByteArray? = oneAtATime {
        keptPassphrase ?: keep((readItem() as? KeychainRead.Found)?.passphrase)
    }

    override fun readOrCreate(): ByteArray? = oneAtATime {
        when (val item = readItem()) {
            is KeychainRead.Found -> keep(item.passphrase)
            KeychainRead.Missing -> keep(create())
            KeychainRead.Failed -> null
        }
    }

    override fun delete() = oneAtATime {
        keptPassphrase = null
        withQuery { SecItemDelete(it) }
        Unit
    }

    private fun keep(passphrase: ByteArray?): ByteArray? {
        keptPassphrase = passphrase
        return passphrase
    }

    private fun create(): ByteArray? {
        val passphrase = ByteArray(PASSPHRASE_BYTES)
        val randomStatus = passphrase.usePinned {
            SecRandomCopyBytes(kSecRandomDefault, PASSPHRASE_BYTES.convert(), it.addressOf(0))
        }
        return passphrase.takeIf { randomStatus == errSecSuccess && addItem(it) == errSecSuccess }
    }

    private fun readItem(): KeychainRead = memScoped {
        val result = alloc<CFTypeRefVar>()
        val status = withQuery(kSecReturnData to kCFBooleanTrue, kSecMatchLimit to kSecMatchLimitOne) {
            SecItemCopyMatching(it, result.ptr)
        }
        when (status) {
            errSecSuccess -> foundItem((CFBridgingRelease(result.value) as? NSData)?.toByteArray())
            errSecItemNotFound -> KeychainRead.Missing
            else -> KeychainRead.Failed
        }
    }

    private fun foundItem(bytes: ByteArray?): KeychainRead =
        if (bytes?.size == PASSPHRASE_BYTES) KeychainRead.Found(bytes) else KeychainRead.Failed

    private fun addItem(passphrase: ByteArray): Int {
        val data = CFBridgingRetain(passphrase.toData())
        try {
            return withQuery(
                kSecValueData to data,
                kSecAttrAccessible to kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly,
            ) { SecItemAdd(it, null) }
        } finally {
            CFRelease(data)
        }
    }

    private fun withQuery(vararg more: Pair<CFStringRef?, CFTypeRef?>, call: (CFDictionaryRef?) -> Int): Int {
        val serviceText = CFBridgingRetain(service)
        val accountText = CFBridgingRetain(ACCOUNT)
        val query = CFDictionaryCreateMutable(
            null,
            0,
            kCFTypeDictionaryKeyCallBacks.ptr,
            kCFTypeDictionaryValueCallBacks.ptr,
        )
        try {
            CFDictionaryAddValue(query, kSecClass, kSecClassGenericPassword)
            CFDictionaryAddValue(query, kSecAttrService, serviceText)
            CFDictionaryAddValue(query, kSecAttrAccount, accountText)
            CFDictionaryAddValue(query, kSecAttrSynchronizable, kCFBooleanFalse)
            more.forEach { (key, value) -> CFDictionaryAddValue(query, key, value) }
            return call(query)
        } finally {
            CFRelease(query)
            CFRelease(accountText)
            CFRelease(serviceText)
        }
    }

    private fun <T> oneAtATime(block: () -> T): T {
        lock.lock()
        try {
            return block()
        } finally {
            lock.unlock()
        }
    }
}

private sealed interface KeychainRead {
    class Found(val passphrase: ByteArray) : KeychainRead
    data object Missing : KeychainRead
    data object Failed : KeychainRead
}

private fun ByteArray.toData(): NSData = usePinned { NSData.create(bytes = it.addressOf(0), length = size.convert()) }

private fun NSData.toByteArray(): ByteArray? = bytes?.readBytes(length.toInt())
