package id.santap.core.data.source.local.security

/** A ciphertext and its initialisation vector, both Base64 text so the value can be kept in preferences. */
data class EncryptedValue(val iv: String, val data: String)
