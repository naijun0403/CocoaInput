package jp.axer.cocoainput.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EditBox.class)
public interface EditBoxAccessor {

    @Accessor("font")
    Font cocoaInput$getFont();

    @Accessor("value")
    String cocoaInput$getValue();

    @Accessor("value")
    void cocoaInput$setValue(String value);

    @Accessor("bordered")
    boolean cocoaInput$isBordered();

    @Invoker("onValueChange")
    void cocoaInput$onValueChange(String text);
}
