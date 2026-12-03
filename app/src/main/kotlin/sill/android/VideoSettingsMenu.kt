package sill.android

import android.view.View
import android.widget.PopupMenu
import sill.protocol.HostSettings
import sill.protocol.VideoSetting

private data class Choice(val label: String, val value: Any)

private val qualityChoices = listOf(
    Choice("Low · 4 Mbps", 4_000_000L),
    Choice("Efficient · 8 Mbps", 8_000_000L),
    Choice("Balanced · 15 Mbps", 15_000_000L),
    Choice("High · 25 Mbps", 25_000_000L),
    Choice("Pro · 40 Mbps", 40_000_000L),
    Choice("Ultra · 80 Mbps", 80_000_000L),
    Choice("Extreme · 150 Mbps", 150_000_000L),
)

internal fun showVideoSettingsMenu(
    anchor: View,
    state: HostSettings,
    change: (VideoSetting, Any) -> Unit,
) {
    val popup = PopupMenu(anchor.context, anchor)

    fun addSetting(setting: VideoSetting, title: String, choices: List<Choice>, customLabel: String = "Custom") {
        val current = state[setting] ?: return
        val currentLabel = choices.firstOrNull { it.value == current }?.label ?: customLabel
        val submenu = popup.menu.addSubMenu("$title · $currentLabel")
        for (choice in choices) {
            submenu.add(choice.label).apply {
                isCheckable = true
                isChecked = choice.value == current
                setOnMenuItemClickListener {
                    if (choice.value != current) change(setting, choice.value)
                    true
                }
            }
        }
    }

    val bitrate = state[VideoSetting.QUALITY] as? Long
    val rate = state[VideoSetting.FRAME_RATE] as? Long
    addSetting(VideoSetting.QUALITY, "Quality", qualityChoices, "${(bitrate ?: 0) / 1_000_000.0} Mbps")
    addSetting(VideoSetting.RESOLUTION, "Resolution", listOf(Choice("Standard", 1.0), Choice("Retina", 2.0)))
    addSetting(VideoSetting.FRAME_RATE, "Frame rate limit", listOf(Choice("60 fps", 60L), Choice("120 fps", 120L)), "$rate fps")
    val toggle = listOf(Choice("Off", false), Choice("On", true))
    addSetting(VideoSetting.ENCODING_SPEED, "Prioritize encoding speed", toggle)
    if (state.virtualDisplayAvailable) addSetting(VideoSetting.VIRTUAL_DISPLAY, "Virtual display", toggle)
    popup.show()
}
