package dev.taiphuong.motif.feature.widget.impl

import android.app.Presentation
import android.content.Context
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlinx.coroutines.CompletableDeferred

private const val DISPLAY_NAME = "motif-widgets"
private const val DISPLAY_SIDE = 64
private const val MOST_IMAGES = 2

internal fun interface OffScreenDisplay {
    suspend fun draw(content: @Composable () -> Unit): Bitmap
}

internal class InvisibleDisplay(private val context: Context) : OffScreenDisplay {
    override suspend fun draw(content: @Composable () -> Unit): Bitmap {
        val surface = ImageReader.newInstance(DISPLAY_SIDE, DISPLAY_SIDE, PixelFormat.RGBA_8888, MOST_IMAGES)
        surface.setOnImageAvailableListener({ it.acquireLatestImage()?.close() }, Handler(Looper.getMainLooper()))
        try {
            val display = openDisplay(surface)
            try {
                return drawOn(display, content)
            } finally {
                display.release()
            }
        } finally {
            surface.close()
        }
    }

    private fun openDisplay(surface: ImageReader): VirtualDisplay =
        context.getSystemService(DisplayManager::class.java).createVirtualDisplay(
            DISPLAY_NAME,
            DISPLAY_SIDE,
            DISPLAY_SIDE,
            context.resources.displayMetrics.densityDpi,
            surface.surface,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY,
        )

    private suspend fun drawOn(display: VirtualDisplay, content: @Composable () -> Unit): Bitmap {
        val window = Presentation(context, display.display)
        val owner = DrawingOwner()
        try {
            val drawnLayer = CompletableDeferred<GraphicsLayer>()
            val view = ComposeView(window.context).apply {
                setContent { Recorded(onDrawn = drawnLayer::complete, content = content) }
            }
            window.setContentView(view)
            checkNotNull(window.window).decorView.belongTo(owner)
            window.show()
            return drawnLayer.await().toImageBitmap().asAndroidBitmap()
        } finally {
            owner.end()
            window.dismiss()
        }
    }

    private fun View.belongTo(owner: DrawingOwner) {
        setViewTreeLifecycleOwner(owner)
        setViewTreeSavedStateRegistryOwner(owner)
    }
}

@Composable
private fun Recorded(onDrawn: (GraphicsLayer) -> Unit, content: @Composable () -> Unit) {
    val layer = rememberGraphicsLayer()
    Box(
        Modifier
            .size(0.dp)
            .wrapContentSize(Alignment.TopStart, unbounded = true)
            .clearAndSetSemantics { }
            .drawWithContent {
                layer.record { this@drawWithContent.drawContent() }
                onDrawn(layer)
            },
    ) {
        content()
    }
}

private class DrawingOwner : SavedStateRegistryOwner {
    private val registry = LifecycleRegistry(this)
    private val controller = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = registry
    override val savedStateRegistry: SavedStateRegistry get() = controller.savedStateRegistry

    init {
        controller.performRestore(Bundle())
        registry.currentState = Lifecycle.State.RESUMED
    }

    fun end() {
        registry.currentState = Lifecycle.State.DESTROYED
    }
}
