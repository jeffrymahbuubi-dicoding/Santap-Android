package id.santap.core.data.fake

import id.santap.core.data.source.local.security.EncryptedValue
import id.santap.core.data.source.local.security.PassphraseCipher
import java.security.GeneralSecurityException

/** Reversible stand-in for the Keystore cipher: the "ciphertext" is the plain bytes in hex with a marker iv. */
class FakePassphraseCipher : PassphraseCipher {

    var failDecrypt = false
    var encryptCount = 0
        private set

    override fun encrypt(plain: ByteArray): EncryptedValue {
        encryptCount++
        return EncryptedValue(IV, plain.joinToString("") { "%02x".format(it) })
    }

    override fun decrypt(value: EncryptedValue): ByteArray {
        if (failDecrypt || value.iv != IV) throw GeneralSecurityException("key is gone")
        return value.data.chunked(2).map { it.toInt(HEX_RADIX).toByte() }.toByteArray()
    }

    private companion object {
        const val IV = "test-iv"
        const val HEX_RADIX = 16
    }
}
