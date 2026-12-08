package triangled.overlaymod.client.feature

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import triangled.overlaymod.client.OverlayModConfig

object ChatPeek {
    private var keyHeld = false
    private var toggledOn = false

    @JvmStatic
    var isPeeking = false
        private set

    fun setKeyHeld(held: Boolean) {
        if (held && !keyHeld && OverlayModConfig.chatPeekToggle) {
            toggledOn = !toggledOn
        }
        keyHeld = held
    }

    fun init() {
        ClientTickEvents.END_CLIENT_TICK.register { minecraft ->
            val featureEnabled = OverlayModConfig.enabled && OverlayModConfig.chatPeekEnabled
            if (!featureEnabled || !OverlayModConfig.chatPeekToggle) {
                toggledOn = false
            }
            val shouldPeek =
                featureEnabled && (if (OverlayModConfig.chatPeekToggle) toggledOn else keyHeld)
            if (isPeeking && !shouldPeek) {
                minecraft.gui.hud.chat.resetChatScroll()
            }
            isPeeking = shouldPeek
        }
    }
}
