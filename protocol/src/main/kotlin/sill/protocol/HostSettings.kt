package sill.protocol

/** Video controls carried by Sill's hostSettings and changeSettings messages. */
enum class VideoSetting(val key: String) {
    QUALITY("bitrate"),
    RESOLUTION("captureScale"),
    FRAME_RATE("maxFPS"),
    ENCODING_SPEED("prioritizeSpeed"),
    VIRTUAL_DISPLAY("virtualDisplay"),
}

class HostSettings private constructor(private val state: Map<String, Any?>) {
    private val values = state.obj("settings").orEmpty()

    val answering = state.long("answering")
    val virtualDisplayAvailable = state.bool("virtualDisplayAvailable") == true
    val onVirtualDisplay = state.obj("stream")?.bool("onVirtualDisplay")

    operator fun get(setting: VideoSetting): Any? = when (setting) {
        VideoSetting.QUALITY, VideoSetting.FRAME_RATE -> values.long(setting.key)
        VideoSetting.RESOLUTION -> values.double(setting.key)
        VideoSetting.ENCODING_SPEED, VideoSetting.VIRTUAL_DISPLAY -> values.bool(setting.key)
    }

    fun needsChange(setting: VideoSetting, value: Any): Boolean =
        get(setting)?.let { it != value } == true

    companion object {
        fun parse(state: Map<String, Any?>): HostSettings? =
            state.obj("settings")?.let { HostSettings(state) }
    }
}
