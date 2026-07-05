package jp.axer.cocoainput.arch.wayland;

import com.sun.jna.Callback;
import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.WString;

public interface Handle extends Library {

    Handle INSTANCE = Native.loadLibrary("caramelchatwl", Handle.class);

    void initialize(
        long display,
        PreeditCallback preedit,
        PreeditNullCallback preeditNull,
        DoneCallback done,
        RectCallback rect,
        Callback log,
        Callback error,
        Callback debug
    );

    void setFocus(boolean flag);

    interface PreeditCallback extends Callback {
        void invoke(WString text);
    }

    interface PreeditNullCallback extends Callback {
        void invoke();
    }

    interface DoneCallback extends Callback {
        void invoke(WString text);
    }

    interface RectCallback extends Callback {
        int invoke(Pointer rect);
    }
}
