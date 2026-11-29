package id.santap.core.data.source.local.security

/** Keeps the encrypted passphrase between app starts. */
interface PassphraseStore {
    fun load(): EncryptedValue?

    fun save(value: EncryptedValue)

    fun clear()
}
