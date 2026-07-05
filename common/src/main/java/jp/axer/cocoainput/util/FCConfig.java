package jp.axer.cocoainput.util;

public final class FCConfig extends TinyConfig implements ConfigPack {

    @Entry(comment = "AdvancedPreeditDraw - Is preedit marking - Default:true")
    public static boolean advancedPreeditDraw = true;
    @Entry(comment = "NativeCharTyped - Is text inserted with native way - Default:true")
    public static boolean nativeCharTyped = true;
    @Entry(comment = "InlinePreedit - Draw Minecraft IME preedit inside text boxes instead of the floating IME box - Default:true")
    public static boolean inlinePreedit = true;

    @Override
    public boolean isAdvancedPreeditDraw() {
        return advancedPreeditDraw;
    }

    @Override
    public boolean isNativeCharTyped() {
        return nativeCharTyped;
    }

    @Override
    public boolean isInlinePreedit() {
        return inlinePreedit;
    }
}
