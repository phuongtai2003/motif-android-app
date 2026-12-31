package dev.taiphuong.motif.feature.settings.impl.component

import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.core.app.ActivityOptionsCompat

internal class FakePermissionDialog : ActivityResultRegistryOwner {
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
