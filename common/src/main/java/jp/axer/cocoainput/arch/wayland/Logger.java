package jp.axer.cocoainput.arch.wayland;

import com.sun.jna.Callback;
import org.slf4j.LoggerFactory;

public final class Logger {

    private static final org.slf4j.Logger LOGGER_JAVA = LoggerFactory.getLogger("CocoaInputWayland:Java");
    private static final org.slf4j.Logger LOGGER_NATIVE = LoggerFactory.getLogger("CocoaInputWayland:Native");

    public static void log(String msg, Object... data) {
        LOGGER_JAVA.info(msg, data);
    }

    public static void error(String msg, Object... data) {
        LOGGER_JAVA.error(msg, data);
    }

    public static void debug(String msg, Object... data) {
        LOGGER_JAVA.debug(msg, data);
    }

    public static Callback nativeLog = new Callback() {
        public void invoke(String msg) {
            LOGGER_NATIVE.info(msg);
        }
    };

    public static Callback nativeError = new Callback() {
        public void invoke(String msg) {
            LOGGER_NATIVE.error(msg);
        }
    };

    public static Callback nativeDebug = new Callback() {
        public void invoke(String msg) {
            LOGGER_NATIVE.debug(msg);
        }
    };
}
