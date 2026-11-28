package net.astrorbits.differangle.client.media

import net.astrorbits.differangle.media.MediaBackend
import net.fabricmc.loader.api.FabricLoader
import org.slf4j.LoggerFactory

private val LOGGER = LoggerFactory.getLogger("Differangle")

/**
 * WaterMedia is optional at runtime. Only [WaterMediaBackendHolder] may name its classes, so this
 * object stays loadable on clients that do not install it.
 */
object WaterMediaSupport {
    val available: Boolean = FabricLoader.getInstance().isModLoaded("watermedia")

    init {
        if (!available) LOGGER.warn("[media] watermedia is not installed; video and Bilibili screens stay blank")
    }

    fun createBackend(): MediaBackend? = if (available) WaterMediaBackendHolder.create() else null
}

internal object WaterMediaBackendHolder {
    fun create(): MediaBackend = WaterMediaBackend()
}
