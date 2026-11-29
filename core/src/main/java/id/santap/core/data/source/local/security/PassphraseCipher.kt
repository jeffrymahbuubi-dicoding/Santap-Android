package id.santap.core.data.source.local.security

/** Protects the database passphrase while it sits in storage. */
interface PassphraseCipher {
    fun encrypt(plain: ByteArray): EncryptedValue

    fun decrypt(value: EncryptedValue): ByteArray
}
