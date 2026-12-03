package sill.protocol

import kotlin.math.min

/** Scope a viewport's resize request to a window selected by this client. */
class WindowFit {
    private var requested: Source.Window? = null
    private var active: Source = Source.None

    val activeWindowId: Long? get() = requested?.takeIf { it == active }?.id
    val canSendViewport: Boolean get() = activeWindowId != null || active == Source.Desktop

    fun select(source: Source) {
        requested = source as? Source.Window
    }

    fun observe(source: Source) {
        if (active != source && source != requested) requested = null
        active = source
    }

    fun viewportScale(textScale: Double?): Double? = textScale.takeIf { activeWindowId != null }

    companion object {
        const val MAX_ZOOM = 5f

        /** The Mac reports its actual window size in points, independent of encoder resolution. */
        fun fallbackZoom(
            panelWidth: Double,
            panelHeight: Double,
            window: WindowInfo?,
            textScale: Double?,
        ): Float {
            if (textScale == null || window == null || window.width <= 0 || window.height <= 0) return 1f
            val fittedScale = min(panelWidth / window.width, panelHeight / window.height)
            if (fittedScale <= 0) return 1f
            val zoom = (textScale / fittedScale).toFloat().coerceIn(1f, MAX_ZOOM)
            return if (zoom > 1.01f) zoom else 1f
        }
    }
}
