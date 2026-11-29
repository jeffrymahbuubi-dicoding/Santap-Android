package id.santap.core.data.source.local.security

import android.content.Context
import androidx.core.content.edit

class PreferencePassphraseStore(context: Context) : PassphraseStore {

    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    override fun load(): EncryptedValue? {
        val iv = preferences.getString(KEY_IV, null)
        val data = preferences.getString(KEY_DATA, null)
        return if (iv == null || data == null) null else EncryptedValue(iv, data)
    }

    override fun save(value: EncryptedValue) {
        preferences.edit(commit = true) {
            putString(KEY_IV, value.iv)
            putString(KEY_DATA, value.data)
        }
    }

    override fun clear() {
        preferences.edit(commit = true) { clear() }
    }

    private companion object {
        const val FILE_NAME = "santap_db_key"
        const val KEY_IV = "iv"
        const val KEY_DATA = "data"
    }
}
