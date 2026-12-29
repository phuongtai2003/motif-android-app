package dev.taiphuong.motif.core.database.di

import dev.taiphuong.motif.core.database.MotifDatabase
import dev.taiphuong.motif.core.database.gate.DatabaseGate
import dev.taiphuong.motif.core.database.passphrase.DatabasePassphrase
import kotlin.test.assertSame
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.core.Koin
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class DatabaseModuleTest {
    private lateinit var koin: Koin

    @Before
    fun startKoinWithTheDatabase() {
        koin = startKoin {
            androidContext(RuntimeEnvironment.getApplication())
            modules(databaseModule)
        }.koin
    }

    @After
    fun closeKoin() = stopKoin()

    @Test
    fun `the passphrase is one instance`() {
        assertSame(koin.get<DatabasePassphrase>(), koin.get<DatabasePassphrase>())
    }

    @Test
    fun `the gate is one instance`() {
        assertSame(koin.get<DatabaseGate>(), koin.get<DatabaseGate>())
    }

    @Test
    fun `the database is one instance`() {
        assertSame(koin.get<MotifDatabase>(), koin.get<MotifDatabase>())
    }
}
