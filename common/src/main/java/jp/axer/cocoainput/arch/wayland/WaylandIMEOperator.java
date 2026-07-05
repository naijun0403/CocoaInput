package jp.axer.cocoainput.arch.wayland;

import jp.axer.cocoainput.plugin.IMEOperator;
import jp.axer.cocoainput.plugin.IMEReceiver;

public final class WaylandIMEOperator implements IMEOperator {

    public final IMEReceiver owner;
    private boolean focused = false;

    public WaylandIMEOperator(IMEReceiver owner) {
        this.owner = owner;
    }

    @Override
    public void setFocused(boolean inFocused) {
        if (inFocused == focused) {
            return;
        }

        focused = inFocused;
        Logger.debug("setFocusedCalled " + inFocused);
        if (inFocused) {
            WaylandController.focusedOperator = this;
            Handle.INSTANCE.setFocus(true);
        } else if (WaylandController.focusedOperator == this) {
            if (WaylandController.handlesNativePreedit()) {
                owner.insertText("", 0, 0);
            }
            WaylandController.focusedOperator = null;
            Handle.INSTANCE.setFocus(false);
        }
    }

    @Override
    public void discardMarkedText() {
        if (WaylandController.handlesNativePreedit()) {
            owner.insertText("", 0, 0);
        }
    }

    @Override
    public void removeInstance() {
        if (WaylandController.focusedOperator == this) {
            WaylandController.focusedOperator = null;
            Handle.INSTANCE.setFocus(false);
        }
    }
}
