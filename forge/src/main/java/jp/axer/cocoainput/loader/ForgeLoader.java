package jp.axer.cocoainput.loader;

import java.util.function.Consumer;
import jp.axer.cocoainput.CocoaInput;
import jp.axer.cocoainput.util.ModLogger;
import jp.axer.cocoainput.util.FCConfig;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod(CocoaInput.MOD_ID)
public final class ForgeLoader {

    private CocoaInput instance;
    private final FMLJavaModLoadingContext context;

    public ForgeLoader(FMLJavaModLoadingContext context) {
        this.context = context;
        FMLClientSetupEvent.getBus(context.getModBusGroup()).addListener(this::setup);
        ScreenEvent.Opening.BUS.addListener((Consumer<ScreenEvent.Opening>) this::didChangeGui);
        ScreenEvent.Closing.BUS.addListener(event -> this.didChangeGui(event));
    }

    private void setup(final FMLClientSetupEvent event) {
        this.instance = new CocoaInput("MinecraftForge", ModList.getModFileById("cocoainput").getFile().getFilePath().toString());
        ModLogger.log("Forge config setup");
        ModLogger.log("Config path:" + FMLPaths.CONFIGDIR.get().resolve("cocoainput.json").toString());
        FCConfig.init("cocoainput", FMLPaths.CONFIGDIR.get().resolve("cocoainput.json"), FCConfig.class);
        context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () -> new ConfigScreenHandler.ConfigScreenFactory((mc, modListScreen) -> new FCConfig().getScreen(modListScreen)));
        CocoaInput.config = new FCConfig();
        ModLogger.log("ConfigPack:" + CocoaInput.config.isAdvancedPreeditDraw() + " " + CocoaInput.config.isNativeCharTyped() + " " + CocoaInput.config.isInlinePreedit());
    }

    public void didChangeGui(ScreenEvent.Opening event) {
        if (this.instance != null) {
            this.instance.distributeScreen(event.getScreen());
        }
    }

    public void didChangeGui(ScreenEvent.Closing event) {
        if (this.instance != null) {
            this.instance.distributeScreen(event.getScreen());
        }
    }
}
