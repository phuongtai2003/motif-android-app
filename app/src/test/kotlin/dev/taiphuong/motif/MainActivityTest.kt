package dev.taiphuong.motif

import android.content.Context
import android.content.Intent
import android.os.Parcel
import dev.taiphuong.motif.core.testing.fake.SilentDesignStorage
import dev.taiphuong.motif.domain.design.repository.DesignStorage
import dev.taiphuong.motif.shared.start.MainViewModel
import java.io.ObjectInputStream
import java.io.Serializable
import kotlin.test.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.android.getKoin
import org.koin.androidx.viewmodel.ext.android.getViewModel
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

private var readObjects = 0

@RunWith(RobolectricTestRunner::class)
class MainActivityTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    @Before
    fun keepTheRealDatabaseClosed() {
        RuntimeEnvironment.getApplication().getKoin().declare<DesignStorage>(SilentDesignStorage())
    }

    @Test
    fun `an object that another app puts in the start intent is never read`() {
        val intent = Intent(context, MainActivity::class.java).putExtra("object", ObjectOfAnotherApp())

        val activity = Robolectric.buildActivity(MainActivity::class.java, intent.sentByAnotherApp()).create().get()
        activity.getViewModel<MainViewModel>()

        assertEquals(0, readObjects)
    }

    @Test
    fun `everything that another app puts in the start intent is gone after the start`() {
        val intent = Intent(context, MainActivity::class.java).putExtra("object", ObjectOfAnotherApp())

        val activity = Robolectric.buildActivity(MainActivity::class.java, intent.sentByAnotherApp()).create().get()

        assertEquals(emptySet(), activity.intent.extras?.keySet().orEmpty())
    }

    private fun Intent.sentByAnotherApp(): Intent {
        val parcel = Parcel.obtain()
        writeToParcel(parcel, 0)
        parcel.setDataPosition(0)
        return Intent.CREATOR.createFromParcel(parcel).also { it.setExtrasClassLoader(javaClass.classLoader) }
    }
}

private class ObjectOfAnotherApp : Serializable {
    private fun readObject(input: ObjectInputStream) {
        input.defaultReadObject()
        readObjects++
    }
}
