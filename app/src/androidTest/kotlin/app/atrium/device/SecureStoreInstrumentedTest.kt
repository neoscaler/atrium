package app.atrium.device

import android.content.Context
import androidx.security.crypto.MasterKey
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.atrium.core.datastore.SecureStore
import app.atrium.core.model.ServerConfig
import java.security.KeyStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SecureStoreInstrumentedTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val config = ServerConfig("http://192.168.1.20:2283", "device-test-key")

    @Before
    fun wipeStore() {
        context.deleteSharedPreferences(FILE_NAME)
        deleteMasterKey()
    }

    @After
    fun cleanUp() {
        context.deleteSharedPreferences(FILE_NAME)
        deleteMasterKey()
    }

    @Test
    fun savedConfigSurvivesNewInstanceAndClears() {
        val store = SecureStore(context)
        store.save(config)

        assertEquals(config, store.read())
        assertEquals(config, SecureStore(context).read())

        store.clear()
        assertNull(store.read())
        assertNull(SecureStore(context).read())
    }

    @Test
    fun missingMasterKeyResetsInsteadOfCrashing() {
        val store = SecureStore(context)
        store.save(config)
        deleteMasterKey()

        val restored = SecureStore(context)
        assertNull(restored.read())

        restored.save(config)
        assertEquals(config, restored.read())
    }

    private fun deleteMasterKey() {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        if (keyStore.containsAlias(MasterKey.DEFAULT_MASTER_KEY_ALIAS)) {
            keyStore.deleteEntry(MasterKey.DEFAULT_MASTER_KEY_ALIAS)
        }
    }

    private companion object {
        const val FILE_NAME = "atrium_secure"
    }
}
