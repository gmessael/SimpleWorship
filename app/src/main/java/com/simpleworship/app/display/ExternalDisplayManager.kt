package com.simpleworship.app.display

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Handler
import android.os.Looper
import android.view.Display
import com.simpleworship.app.data.model.LivePresentationState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ExternalDisplayInfo(
    val isConnected: Boolean = false,
    val displayName: String = "Tidak Ada Layar",
    val displayId: Int? = null
)

class ExternalDisplayManager(private val context: Context) {

    private val displayManager =
        context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private var activePresentation: WorshipPresentation? = null
    private var lastNonFrozenState: LivePresentationState = LivePresentationState()
    private var latestState: LivePresentationState = LivePresentationState()

    private val _displayInfo = MutableStateFlow(ExternalDisplayInfo())
    val displayInfo: StateFlow<ExternalDisplayInfo> = _displayInfo.asStateFlow()

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = refreshExternalDisplay()
        override fun onDisplayRemoved(displayId: Int) = refreshExternalDisplay()
        override fun onDisplayChanged(displayId: Int) = refreshExternalDisplay()
    }

    fun startListening() {
        displayManager.registerDisplayListener(displayListener, mainHandler)
        refreshExternalDisplay()
    }

    fun stopListening() {
        displayManager.unregisterDisplayListener(displayListener)
        dismissPresentation()
    }

    fun refreshExternalDisplay() {
        val presentationDisplays =
            displayManager.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION)
        val externalDisplay = presentationDisplays.firstOrNull {
            it.displayId != Display.DEFAULT_DISPLAY
        }

        if (externalDisplay == null) {
            _displayInfo.value = ExternalDisplayInfo(
                isConnected = false,
                displayName = "No External Display",
                displayId = null
            )
            dismissPresentation()
        } else {
            val cleanName = externalDisplay.name?.takeIf { it.isNotBlank() } ?: "External Display"
            _displayInfo.value = ExternalDisplayInfo(
                isConnected = true,
                displayName = cleanName,
                displayId = externalDisplay.displayId
            )
            ensurePresentationShowing(externalDisplay)
        }
    }

    private fun ensurePresentationShowing(display: Display) {
        val current = activePresentation
        if (current != null && current.display.displayId == display.displayId && current.isShowing) {
            return
        }
        dismissPresentation()

        val initial = if (latestState.isFrozen) lastNonFrozenState else latestState
        runCatching {
            WorshipPresentation(context, display, initial).also {
                it.show()
                activePresentation = it
            }
        }
    }

    private fun dismissPresentation() {
        runCatching {
            activePresentation?.dismiss()
        }
        activePresentation = null
    }

    /**
     * Pushes live state to the external Presentation.
     * While [state.isFrozen] is true, the external display strictly holds its last frame
     * and ignores all slide changes, navigation, or file-picker updates until unfrozen.
     */
    fun publishState(state: LivePresentationState) {
        latestState = state
        if (state.isFrozen) {
            return
        }
        lastNonFrozenState = state
        activePresentation?.updateRenderState(state)
    }
}
