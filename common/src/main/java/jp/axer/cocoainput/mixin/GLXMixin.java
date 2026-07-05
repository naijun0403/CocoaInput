package jp.axer.cocoainput.mixin;

import java.util.Locale;
import com.mojang.blaze3d.platform.GLX;
import jp.axer.cocoainput.util.ModLogger;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GLX.class)
public final class GLXMixin {

    @Redirect(
        method = "_initGlfw",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwInitHint(II)V")
    )
    private static void redirectPlatformHint(int hint, int value) {
        if (hint == GLFW.GLFW_PLATFORM) {
            String platform = System.getProperty("cocoainput.glfwPlatform", "").trim().toLowerCase(Locale.ROOT);
            if (platform.isEmpty() && Boolean.getBoolean("cocoainput.forceWayland")) {
                platform = "wayland";
            }

            if ("wayland".equals(platform)) {
                GLFW.glfwInitHint(hint, GLFW.GLFW_PLATFORM_WAYLAND);
                ModLogger.log("CocoaInput kept GLFW platform as wayland during Minecraft GLFW init.");
                return;
            }
            if ("x11".equals(platform)) {
                GLFW.glfwInitHint(hint, GLFW.GLFW_PLATFORM_X11);
                return;
            }
        }

        GLFW.glfwInitHint(hint, value);
    }
}
