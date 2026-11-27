package dev.merosssany.cinematica.registry.openers;

import dev.merosssany.cinematica.core.data.scrollingtext.CreditsSettings;
import dev.merosssany.cinematica.core.scenes.CinematicaSceneRenderer;
import dev.merosssany.cinematica.renderer.ScrollingTextScreen;
import net.minecraft.client.gui.screens.Screen;

public class CreditScreenOpener implements CinematicaSceneRenderer<CreditsSettings> {
    public static final String NAME = "credit_screen";
    
    @Override
    public Screen open(CreditsSettings settings) {
        return new ScrollingTextScreen(settings);
    }
    
    @Override
    public Class<CreditsSettings> type() {
        return CreditsSettings.class;
    }
    
    @Override
    public String name() {
        return NAME;
    }
}
