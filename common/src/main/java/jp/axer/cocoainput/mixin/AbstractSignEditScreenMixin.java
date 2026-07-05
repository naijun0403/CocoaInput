package jp.axer.cocoainput.mixin;

import jp.axer.cocoainput.CocoaInput;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.IMEPreeditOverlay;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.joml.Vector2f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractSignEditScreen.class)
public abstract class AbstractSignEditScreenMixin {

    @Shadow
    @Final
    protected SignBlockEntity sign;
    @Shadow
    @Final
    private String[] messages;
    @Shadow
    private int line;
    @Shadow
    private TextFieldHelper signField;
    @Shadow
    private IMEPreeditOverlay preeditOverlay;

    @Unique
    private String cocoaInput$inlinePreedit = "";
    @Unique
    private boolean cocoaInput$renderingInlinePreedit = false;
    @Unique
    private String cocoaInput$previousMessage = "";
    @Unique
    private int cocoaInput$previousCursorPos = 0;
    @Unique
    private int cocoaInput$previousSelectionPos = 0;

    @Inject(method = "preeditUpdated", at = @At("HEAD"), cancellable = true)
    private void cocoaInput$preeditUpdated(PreeditEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!CocoaInput.config.isInlinePreedit()) {
            return;
        }

        preeditOverlay = null;
        if (signField == null) {
            cocoaInput$inlinePreedit = "";
            cir.setReturnValue(true);
            return;
        }

        String text = event == null || event.fullText() == null ? "" : event.fullText();
        cocoaInput$inlinePreedit = cocoaInput$fitComposition(text);
        cir.setReturnValue(true);
    }

    @Inject(method = "charTyped", at = @At("HEAD"))
    private void cocoaInput$clearInlinePreeditOnCharTyped(CharacterEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!CocoaInput.config.isInlinePreedit() || cocoaInput$inlinePreedit.isEmpty() || !event.isAllowedChatCharacter()) {
            return;
        }

        cocoaInput$inlinePreedit = "";
        preeditOverlay = null;
    }

    @Inject(method = "extractSignText", at = @At("HEAD"))
    private void cocoaInput$beginInlinePreeditRender(GuiGraphicsExtractor graphics, Vector2f cursorPosOutput, CallbackInfo ci) {
        if (!CocoaInput.config.isInlinePreedit() || cocoaInput$inlinePreedit.isEmpty() || signField == null || cocoaInput$renderingInlinePreedit) {
            return;
        }

        cocoaInput$renderingInlinePreedit = true;
        cocoaInput$previousMessage = messages[line];
        cocoaInput$previousCursorPos = signField.getCursorPos();
        cocoaInput$previousSelectionPos = signField.getSelectionPos();

        MergeResult result = cocoaInput$merge(cocoaInput$previousMessage, cocoaInput$previousCursorPos, cocoaInput$previousSelectionPos, cocoaInput$inlinePreedit);
        messages[line] = result.text;
        signField.setCursorPos(result.cursor);
        signField.setSelectionPos(result.cursor);
        preeditOverlay = null;
    }

    @Inject(method = "extractSignText", at = @At("RETURN"))
    private void cocoaInput$endInlinePreeditRender(GuiGraphicsExtractor graphics, Vector2f cursorPosOutput, CallbackInfo ci) {
        if (!cocoaInput$renderingInlinePreedit) {
            return;
        }

        if (signField != null) {
            messages[line] = cocoaInput$previousMessage;
            signField.setCursorPos(cocoaInput$previousCursorPos);
            signField.setSelectionPos(cocoaInput$previousSelectionPos);
        }
        cocoaInput$renderingInlinePreedit = false;
    }

    @Unique
    private String cocoaInput$fitComposition(String fullPreedit) {
        if (fullPreedit.isEmpty() || signField == null) {
            return "";
        }

        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < fullPreedit.length(); ) {
            int codepoint = fullPreedit.codePointAt(i);
            int next = i + Character.charCount(codepoint);
            String candidate = builder.toString() + fullPreedit.substring(i, next);
            if (!cocoaInput$isValidComposition(candidate)) {
                break;
            }
            builder.appendCodePoint(codepoint);
            i = next;
        }
        return builder.toString();
    }

    @Unique
    private boolean cocoaInput$isValidComposition(String composition) {
        String mergedText = cocoaInput$merge(messages[line], signField.getCursorPos(), signField.getSelectionPos(), composition).text;
        return Minecraft.getInstance().font.width(mergedText) <= sign.getMaxTextLineWidth();
    }

    @Unique
    private static MergeResult cocoaInput$merge(String original, int cursor, int selection, String composition) {
        int length = original.length();
        int start = Math.max(0, Math.min(Math.min(cursor, selection), length));
        int end = Math.max(0, Math.min(Math.max(cursor, selection), length));
        String text = original.substring(0, start) + composition + original.substring(end);
        return new MergeResult(text, start + composition.length());
    }

    @Unique
    private record MergeResult(String text, int cursor) { }
}
