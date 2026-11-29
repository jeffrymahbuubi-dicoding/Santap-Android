package id.santap.core.data.fake

import id.santap.core.data.source.local.security.EncryptedValue
import id.santap.core.data.source.local.security.PassphraseStore

class FakePassphraseStore(var value: EncryptedValue? = null) : PassphraseStore {

    var saveCount = 0
        private set
    var clearCount = 0
        private set

    override fun load(): EncryptedValue? = value

    override fun save(value: EncryptedValue) {
        saveCount++
        this.value = value
    }

    override fun clear() {
        clearCount++
        value = null
    }
}
