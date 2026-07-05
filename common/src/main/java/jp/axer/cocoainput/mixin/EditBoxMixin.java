package jp.axer.cocoainput.mixin;

import java.util.Objects;
import java.util.function.Consumer;
import jp.axer.cocoainput.CocoaInput;
import jp.axer.cocoainput.wrapper.EditBoxWrapper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.IMEPreeditOverlay;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.PreeditEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EditBox.class)
public abstract class EditBoxMixin {

    @Shadow
    private String value;
    @Shadow
    private int displayPos;
    @Shadow
    private int cursorPos;
    @Shadow
    private int highlightPos;
    @Shadow
    private Consumer<String> responder;
    @Shadow
    private IMEPreeditOverlay preeditOverlay;
    @Shadow
    protected abstract void scrollTo(int pos);

    @Unique
    EditBoxWrapper wrapper;
    @Unique
    private String cocoaInput$inlinePreedit = "";
    @Unique
    private String cocoaInput$lastInlineResponderValue = null;
    @Unique
    private boolean cocoaInput$renderingInlinePreedit = false;
    @Unique
    private String cocoaInput$previousValue = "";
    @Unique
    private int cocoaInput$previousDisplayPos = 0;
    @Unique
    private int cocoaInput$previousCursorPos = 0;
    @Unique
    private int cocoaInput$previousHighlightPos = 0;

    @Inject(
        method = "<init>(Lnet/minecraft/client/gui/Font;IIIILnet/minecraft/client/gui/components/EditBox;Lnet/minecraft/network/chat/Component;)V",
        at = @At("RETURN")
    )
    private void init(CallbackInfo ci) {
        wrapper = new EditBoxWrapper((EditBox) (Object) this);
    }

    @Inject(method = "setFocused", at = @At("HEAD"))
    private void setFocused(boolean b, CallbackInfo ci) {
        wrapper.setFocused(b);
    }

    @Inject(method = "setCanLoseFocus", at = @At("HEAD"))
    private void setCanLoseFocus(boolean b, CallbackInfo ci) {
        wrapper.setCanLoseFocus(b);
    }

    @Inject(method = "setValue", at = @At("HEAD"))
    private void cocoaInput$clearInlinePreeditOnSetValue(String value, CallbackInfo ci) {
        if (!CocoaInput.config.isInlinePreedit() || cocoaInput$inlinePreedit.isEmpty()) {
            return;
        }
        cocoaInput$inlinePreedit = "";
        cocoaInput$lastInlineResponderValue = null;
        preeditOverlay = null;
    }

    @Inject(method = "preeditUpdated", at = @At("HEAD"), cancellable = true)
    private void cocoaInput$preeditUpdated(PreeditEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!CocoaInput.config.isInlinePreedit()) {
            return;
        }

        preeditOverlay = null;
        String text = event == null || event.fullText() == null ? "" : event.fullText();
        if (!Objects.equals(cocoaInput$inlinePreedit, text)) {
            cocoaInput$inlinePreedit = text;
            cocoaInput$notifyInlineResponder();
        }
        cir.setReturnValue(true);
    }

    @Inject(method = "charTyped", at = @At("HEAD"))
    private void cocoaInput$clearInlinePreeditOnCharTyped(CharacterEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!CocoaInput.config.isInlinePreedit() || cocoaInput$inlinePreedit.isEmpty() || !event.isAllowedChatCharacter()) {
            return;
        }

        cocoaInput$inlinePreedit = "";
        cocoaInput$lastInlineResponderValue = null;
        preeditOverlay = null;
    }

    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"))
    private void cocoaInput$beginInlinePreeditRender(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!CocoaInput.config.isInlinePreedit() || cocoaInput$inlinePreedit.isEmpty() || cocoaInput$renderingInlinePreedit) {
            return;
        }

        cocoaInput$renderingInlinePreedit = true;
        cocoaInput$previousValue = value;
        cocoaInput$previousDisplayPos = displayPos;
        cocoaInput$previousCursorPos = cursorPos;
        cocoaInput$previousHighlightPos = highlightPos;

        MergeResult result = cocoaInput$merge(value, cursorPos, highlightPos, cocoaInput$inlinePreedit);
        value = result.text;
        cursorPos = result.cursor;
        highlightPos = result.cursor;
        scrollTo(cursorPos);
    }

    @Inject(method = "extractWidgetRenderState", at = @At("RETURN"))
    private void cocoaInput$endInlinePreeditRender(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!cocoaInput$renderingInlinePreedit) {
            return;
        }

        value = cocoaInput$previousValue;
        displayPos = cocoaInput$previousDisplayPos;
        cursorPos = cocoaInput$previousCursorPos;
        highlightPos = cocoaInput$previousHighlightPos;
        cocoaInput$renderingInlinePreedit = false;
    }

    @Unique
    private void cocoaInput$notifyInlineResponder() {
        if (responder == null) {
            cocoaInput$lastInlineResponderValue = cocoaInput$inlinePreedit.isEmpty() ? null : cocoaInput$lastInlineResponderValue;
            return;
        }

        String responderValue = cocoaInput$inlinePreedit.isEmpty()
            ? value
            : cocoaInput$merge(value, cursorPos, highlightPos, cocoaInput$inlinePreedit).text;
        if (!Objects.equals(cocoaInput$lastInlineResponderValue, responderValue)) {
            responder.accept(responderValue);
        }
        cocoaInput$lastInlineResponderValue = cocoaInput$inlinePreedit.isEmpty() ? null : responderValue;
    }

    @Unique
    private static MergeResult cocoaInput$merge(String original, int cursor, int highlight, String composition) {
        int length = original.length();
        int start = Math.max(0, Math.min(Math.min(cursor, highlight), length));
        int end = Math.max(0, Math.min(Math.max(cursor, highlight), length));
        String text = original.substring(0, start) + composition + original.substring(end);
        return new MergeResult(text, start + composition.length());
    }

    @Unique
    private record MergeResult(String text, int cursor) { }
}
