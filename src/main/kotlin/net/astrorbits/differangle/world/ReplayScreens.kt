package net.astrorbits.differangle.world

import net.astrorbits.differangle.media.AudioAttenuation
import net.astrorbits.differangle.media.MediaSourceType
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel

/**
 * 把一块屏幕的播放状态拨到录像里的那一帧。
 *
 * 必须在服务端主线程调用。来源是摄像机时忽略地址。地址不合法时保持屏幕原样并返回 false。
 */
object ReplayScreens {
    fun apply(
        level: ServerLevel,
        pos: BlockPos,
        sourceType: String,
        url: String,
        playing: Boolean,
        loop: Boolean,
        positionSeconds: Double,
        volume: Float,
        audioEnabled: Boolean,
        attenuation: String,
        audibleDistance: Float,
    ): Boolean {
        val screen = runCatching { CameraController.screen(level, pos) }.getOrNull() ?: return false
        val type = runCatching { MediaSourceType.parse(sourceType) }.getOrNull() ?: return false
        val falloff = runCatching { AudioAttenuation.parse(attenuation) }.getOrNull() ?: return false
        val media = runCatching {
            screen.config.media.copy(
                sourceType = type,
                sourceUrl = if (type.isMedia) url else "",
                playing = playing,
                loop = loop,
                audioEnabled = audioEnabled,
                volume = volume.coerceIn(0f, 1f),
                attenuation = falloff,
                audibleDistance = audibleDistance.coerceIn(1f, 256f),
            ).anchored(level.gameTime, positionSeconds.coerceAtLeast(0.0))
        }.getOrNull() ?: return false
        screen.configure(screen.config.copy(media = media))
        return true
    }
}
