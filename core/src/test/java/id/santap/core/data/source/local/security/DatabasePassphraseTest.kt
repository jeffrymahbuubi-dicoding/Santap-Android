package id.santap.core.data.source.local.security

import id.santap.core.data.fake.FakePassphraseCipher
import id.santap.core.data.fake.FakePassphraseStore
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test

class DatabasePassphraseTest {

    private val store = FakePassphraseStore()
    private val cipher = FakePassphraseCipher()
    private var databaseOnDisk = false
    private var deleteCount = 0

    private fun passphrase() = DatabasePassphrase(
        store = store,
        cipher = cipher,
        databaseExists = { databaseOnDisk },
        deleteDatabase = {
            deleteCount++
            databaseOnDisk = false
        }
    )

    @Test
    fun firstRunGeneratesAndSavesAnEncryptedPassphrase() {
        val result = passphrase().get()

        assertEquals(32, result.size)
        assertFalse(result.all { it == 0.toByte() })
        assertEquals(1, store.saveCount)
        assertEquals(1, cipher.encryptCount)
        assertNotNull(store.value)
        assertEquals(0, deleteCount)
    }

    @Test
    fun secondRunReusesTheSavedPassphrase() {
        val first = passphrase().get()
        databaseOnDisk = true

        val second = passphrase().get()

        assertArrayEquals(first, second)
        assertEquals(1, store.saveCount)
        assertEquals(0, deleteCount)
        assertEquals(0, store.clearCount)
    }

    @Test
    fun differentInstallsGetDifferentPassphrases() {
        val first = passphrase().get()
        val other = DatabasePassphrase(FakePassphraseStore(), FakePassphraseCipher(), { false }, {}).get()

        assertFalse(first.contentEquals(other))
    }

    @Test
    fun undecryptableValueDeletesTheDatabaseAndStartsOver() {
        val first = passphrase().get()
        databaseOnDisk = true
        cipher.failDecrypt = true

        val second = passphrase().get()

        assertEquals(1, store.clearCount)
        assertEquals(1, deleteCount)
        assertEquals(2, store.saveCount)
        assertEquals(32, second.size)
        assertFalse(first.contentEquals(second))
        assertNotNull(store.value)
    }

    @Test
    fun malformedStoredValueIsTreatedAsLost() {
        store.value = EncryptedValue("unknown-iv", "zz")
        databaseOnDisk = true

        val result = passphrase().get()

        assertEquals(1, store.clearCount)
        assertEquals(1, deleteCount)
        assertEquals(32, result.size)
    }

    @Test
    fun legacyDatabaseWithoutAStoredKeyIsDeleted() {
        databaseOnDisk = true

        val result = passphrase().get()

        assertEquals(1, deleteCount)
        assertEquals(0, store.clearCount)
        assertEquals(32, result.size)
        assertNotNull(store.value)
        assertFalse(databaseOnDisk)
    }

    @Test
    fun noKeyAndNoDatabaseDeletesNothing() {
        passphrase().get()

        assertEquals(0, deleteCount)
        assertEquals(0, store.clearCount)
    }
}
