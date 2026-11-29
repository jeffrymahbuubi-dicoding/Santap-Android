package id.santap.core.data.source.local.security

import java.security.GeneralSecurityException
import java.security.ProviderException
import java.security.SecureRandom

/**
 * Supplies the SQLCipher passphrase: 32 random bytes made once on the device and kept only in encrypted form.
 * A stored value that can no longer be decrypted, or a database file without any stored key, means the old file
 * cannot be opened any more: it is deleted and a new key is made, so the app starts with a fresh cache.
 */
class DatabasePassphrase(
    private val store: PassphraseStore,
    private val cipher: PassphraseCipher,
    private val databaseExists: () -> Boolean,
    private val deleteDatabase: () -> Unit,
    private val random: SecureRandom = SecureRandom()
) {

    @Synchronized
    fun get(): ByteArray {
        val stored = store.load()
        if (stored != null) {
            decryptOrNull(stored)?.let { return it }
            store.clear()
            deleteDatabase()
        } else if (databaseExists()) {
            deleteDatabase()
        }
        return create()
    }

    private fun decryptOrNull(value: EncryptedValue): ByteArray? = try {
        cipher.decrypt(value)
    } catch (exception: GeneralSecurityException) {
        null
    } catch (exception: IllegalArgumentException) {
        null
    } catch (exception: ProviderException) {
        null
    }

    private fun create(): ByteArray {
        val passphrase = ByteArray(PASSPHRASE_BYTES)
        random.nextBytes(passphrase)
        store.save(cipher.encrypt(passphrase))
        return passphrase
    }

    private companion object {
        const val PASSPHRASE_BYTES = 32
    }
}
