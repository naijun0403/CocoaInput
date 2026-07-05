package jp.axer.cocoainput.loader;

import java.util.Locale;
import jp.axer.cocoainput.util.ModLogger;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import org.lwjgl.glfw.GLFW;

public final class GlfwPlatformPreLaunch implements PreLaunchEntrypoint {

    @Override
    public void onPreLaunch() {
        String platform = System.getProperty("cocoainput.glfwPlatform", "").trim().toLowerCase(Locale.ROOT);
        if (platform.isEmpty() && Boolean.getBoolean("cocoainput.forceWayland")) {
            platform = "wayland";
        }
        if (platform.isEmpty()) {
            return;
        }

        int hint;
        if ("wayland".equals(platform)) {
            hint = GLFW.GLFW_PLATFORM_WAYLAND;
        } else if ("x11".equals(platform)) {
            hint = GLFW.GLFW_PLATFORM_X11;
        } else {
            ModLogger.error("Unknown CocoaInput GLFW platform '{}'. Expected 'wayland' or 'x11'.", platform);
            return;
        }

        try {
            GLFW.glfwInitHint(GLFW.GLFW_PLATFORM, hint);
            ModLogger.log("CocoaInput requested GLFW platform: {}", platform);
        } catch (Throwable throwable) {
            ModLogger.error("CocoaInput failed to set GLFW platform '{}'.", platform, throwable);
        }
    }
}
