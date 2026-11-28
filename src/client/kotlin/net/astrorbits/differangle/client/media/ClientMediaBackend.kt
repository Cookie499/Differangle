package net.astrorbits.differangle.client.media

import com.mojang.blaze3d.textures.GpuTextureView
import net.astrorbits.differangle.media.MediaBackend
import net.astrorbits.differangle.media.MediaRequest
import net.astrorbits.differangle.media.MediaSession
import net.astrorbits.differangle.media.MediaSourceType

class ClientMediaBackend(
    private val images: ImageMediaBackend = ImageMediaBackend(),
    private val videos: MediaBackend? = WaterMediaSupport.createBackend(),
) : MediaBackend {
    override fun open(request: MediaRequest): MediaSession = when (request.config.sourceType) {
        MediaSourceType.IMAGE -> images.open(request)
        MediaSourceType.VIDEO, MediaSourceType.BILIBILI ->
            videos?.open(request) ?: UnavailableVideoSession(request)
        else -> throw IllegalArgumentException("Unsupported client media source: ${request.config.sourceType.serializedName}")
    }
}

/** Keeps video and Bilibili screens inert instead of failing the media runtime when WaterMedia is absent. */
private class UnavailableVideoSession(override val request: MediaRequest) : TextureMediaSession {
    override val failure = "watermedia is not installed"
    override fun textureView(): GpuTextureView? = null
    override fun tick() = Unit
    override fun close() = Unit
}
