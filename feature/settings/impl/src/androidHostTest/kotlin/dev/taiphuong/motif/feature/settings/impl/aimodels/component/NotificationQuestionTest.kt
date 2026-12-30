package dev.taiphuong.motif.feature.settings.impl.aimodels.component

import android.Manifest.permission.POST_NOTIFICATIONS
import android.os.Build
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.core.app.ActivityOptionsCompat
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsIntent
import dev.taiphuong.motif.feature.settings.impl.component.needsNotificationQuestion
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class NotificationQuestionTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val modelId = ModelId("a-model")
    private val download = AiModelsIntent.Download(modelId)
    private val permissionDialog = FakePermissionDialog()
    private val receivedIntents = mutableListOf<AiModelsIntent>()

    @Test
    fun `Android 13 without the permission asks`() {
        assertTrue(needsNotificationQuestion(androidVersion = Build.VERSION_CODES.TIRAMISU, isGranted = false))
    }

    @Test
    fun `Android 13 with the permission does not ask`() {
        assertFalse(needsNotificationQuestion(androidVersion = Build.VERSION_CODES.TIRAMISU, isGranted = true))
    }

    @Test
    fun `Android 12 does not ask`() {
        assertFalse(needsNotificationQuestion(androidVersion = Build.VERSION_CODES.S_V2, isGranted = false))
    }

    @Test
    fun `without the permission a download waits for the answer`() {
        send(download)

        assertEquals(listOf<Any?>(POST_NOTIFICATIONS), permissionDialog.askedPermissions)
        assertEquals(emptyList(), receivedIntents)
    }

    @Test
    fun `a download goes on when the answer is no`() {
        send(download)

        composeRule.runOnIdle { permissionDialog.answer(isGranted = false) }

        assertEquals(listOf<AiModelsIntent>(download), receivedIntents)
    }

    @Test
    fun `with the permission a download goes on at once`() {
        shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(POST_NOTIFICATIONS)

        send(download)

        assertEquals(emptyList(), permissionDialog.askedPermissions)
        assertEquals(listOf<AiModelsIntent>(download), receivedIntents)
    }

    @Test
    fun `other actions never ask`() {
        val otherIntents = listOf(
            AiModelsIntent.Stop(modelId),
            AiModelsIntent.Use(modelId),
            AiModelsIntent.GoBack,
        )

        send(*otherIntents.toTypedArray())

        assertEquals(emptyList(), permissionDialog.askedPermissions)
        assertEquals(otherIntents, receivedIntents)
    }

    private fun send(vararg intents: AiModelsIntent) {
        lateinit var onIntent: (AiModelsIntent) -> Unit
        composeRule.setContent {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides permissionDialog) {
                onIntent = withNotificationQuestion { receivedIntents += it }
            }
        }
        composeRule.runOnIdle { intents.forEach(onIntent) }
    }
}

private class FakePermissionDialog : ActivityResultRegistryOwner {
    val askedPermissions = mutableListOf<Any?>()
    private var lastRequestCode = 0

    override val activityResultRegistry = object : ActivityResultRegistry() {
        override fun <I, O> onLaunch(
            requestCode: Int,
            contract: ActivityResultContract<I, O>,
            input: I,
            options: ActivityOptionsCompat?,
        ) {
            lastRequestCode = requestCode
            askedPermissions += input
        }
    }

    fun answer(isGranted: Boolean) {
        activityResultRegistry.dispatchResult(lastRequestCode, isGranted)
    }
}
