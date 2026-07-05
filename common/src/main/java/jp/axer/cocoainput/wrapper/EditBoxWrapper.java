
package jp.axer.cocoainput.wrapper;

import jp.axer.cocoainput.CocoaInput;
import jp.axer.cocoainput.mixin.EditBoxAccessor;
import jp.axer.cocoainput.plugin.IMEOperator;
import jp.axer.cocoainput.plugin.IMEReceiver;
import jp.axer.cocoainput.util.ModLogger;
import jp.axer.cocoainput.util.Rect;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public final class EditBoxWrapper extends IMEReceiver {

    private final EditBox owner;
    private final IMEOperator myIME;

    public EditBoxWrapper(EditBox field) {
        ModLogger.debug("EditBox init: " + field.hashCode());
        owner = field;
        owner.addFormatter(((text, displayOffset) -> Component.literal(text).getVisualOrderText()));
        myIME = CocoaInput.getController().generateIMEOperator(this);
    }

    public void setCanLoseFocus(boolean newParam) {
        if (!newParam) setFocused(true);
    }

    public void setFocused(boolean newParam) {
        myIME.setFocused(newParam);
    }

    @Override
    protected void setText(String text) {
        accessor().cocoaInput$setValue(text);
    }

    @Override
    protected String getText() {
        return accessor().cocoaInput$getValue();
    }

    public boolean isCursorVisible() {
        return cursorVisible;
    }

    @Override
    protected int getCursorPos() {
        return owner.getCursorPosition();
    }

    @Override
    protected void setCursorPos(int cursorPos) {
        owner.moveCursorTo(cursorPos, false);
    }

    @Override
    protected void setSelectionPos(int selectionPos) {
        owner.setHighlightPos(selectionPos);
    }

    @Override
    public Rect getRect() {
        EditBoxAccessor accessor = accessor();
        Font font = accessor.cocoaInput$getFont();
        boolean bordered = accessor.cocoaInput$isBordered();
        return new Rect( // {x,y}
            (font.width(owner.getValue().substring(0, originalCursorPosition)) + (bordered ? owner.getX() + 4 : owner.getX())),
            (font.lineHeight + (bordered ? owner.getY() + (owner.getHeight() - 8) / 2 : owner.getY())),
            owner.getWidth(),
            owner.getHeight()
        );
    }

    @Override
    protected void notifyParent(String text) {
        accessor().cocoaInput$onValueChange(text);
    }

    private EditBoxAccessor accessor() {
        return (EditBoxAccessor) owner;
    }
}
