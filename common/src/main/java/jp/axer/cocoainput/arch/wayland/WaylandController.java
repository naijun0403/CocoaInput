package jp.axer.cocoainput.arch.wayland;

import java.io.IOException;
import java.lang.reflect.Field;
import jp.axer.cocoainput.CocoaInput;
import jp.axer.cocoainput.plugin.CocoaInputController;
import jp.axer.cocoainput.plugin.IMEOperator;
import jp.axer.cocoainput.plugin.IMEReceiver;
import jp.axer.cocoainput.util.Rect;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWNativeWayland;

public final class WaylandController implements CocoaInputController {

    static WaylandIMEOperator focusedOperator = null;

    private static final boolean HANDLE_NATIVE_PREEDIT =
        Boolean.parseBoolean(System.getProperty("cocoainput.waylandNativePreedit", "false"));
    private static final boolean HANDLE_NATIVE_COMMIT =
        Boolean.parseBoolean(System.getProperty("cocoainput.waylandNativeCommit", "false"));

    private final Handle.PreeditCallback preeditCallback = text -> {
        if (!HANDLE_NATIVE_PREEDIT || focusedOperator == null || text == null) {
            return;
        }

        String string = text.toString();
        focusedOperator.owner.setMarkedText(string, string.length(), 0, 0, 0);
    };

    private final Handle.PreeditNullCallback preeditNullCallback = () -> {
        if (HANDLE_NATIVE_PREEDIT && focusedOperator != null) {
            focusedOperator.owner.insertText("", 0, 0);
        }
    };

    private final Handle.DoneCallback doneCallback = text -> {
        if (HANDLE_NATIVE_COMMIT && focusedOperator != null && text != null) {
            focusedOperator.owner.insertText(text.toString(), 0, 0);
        }
    };

    private final Handle.RectCallback rectCallback = pointer -> {
        if (focusedOperator == null) {
            return 1;
        }

        Rect rect = focusedOperator.owner.getRect();
        if (rect == null) {
            return 1;
        }

        double scale = CocoaInput.getScreenScaledFactor();
        float[] buffer = {
            (float) (rect.getX() * scale),
            (float) (rect.getY() * scale),
            (float) (rect.getWidth() * scale),
            (float) (rect.getHeight() * scale)
        };
        pointer.write(0, buffer, 0, 4);
        return 0;
    };

    public WaylandController() throws IOException {
        long display = GLFWNativeWayland.glfwGetWaylandDisplay();
        if (display == 0L) {
            throw new IOException("GLFW Wayland display is not available.");
        }

        Logger.debug("This is Wayland Controller");
        Logger.log(
            "CocoaInput Wayland native IME callbacks: preedit={}, commit={}. Minecraft built-in IME handles disabled callbacks.",
            HANDLE_NATIVE_PREEDIT,
            HANDLE_NATIVE_COMMIT
        );
        CocoaInput.copyLibrary("libcaramelchatwl.so", "wayland/libcaramelchatwl.so");
        Handle.INSTANCE.initialize(
            display,
            preeditCallback,
            preeditNullCallback,
            doneCallback,
            rectCallback,
            Logger.nativeLog,
            Logger.nativeError,
            Logger.nativeDebug
        );
        Logger.debug("WaylandController finished initialize");
    }

    static boolean handlesNativePreedit() {
        return HANDLE_NATIVE_PREEDIT;
    }

    public static boolean isAvailable() {
        try {
            if (GLFW.glfwGetPlatform() != GLFW.GLFW_PLATFORM_WAYLAND) {
                return false;
            }
            return GLFWNativeWayland.glfwGetWaylandDisplay() != 0L;
        } catch (Throwable throwable) {
            return false;
        }
    }

    @Override
    public IMEOperator generateIMEOperator(IMEReceiver ime) {
        return new WaylandIMEOperator(ime);
    }

    @Override
    public void screenOpenNotify(Screen gui) {
        try {
            Field wrapper = gui.getClass().getField("wrapper");
            wrapper.setAccessible(true);
            if (wrapper.get(gui) instanceof IMEReceiver) {
                return;
            }
        } catch (Exception e) {
            /* relax */
        }
        if (focusedOperator != null) {
            focusedOperator.setFocused(false);
            focusedOperator = null;
        }
    }
}
