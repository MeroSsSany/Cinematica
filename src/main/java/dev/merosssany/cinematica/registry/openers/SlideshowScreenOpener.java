package dev.merosssany.cinematica.registry.openers;

import dev.merosssany.cinematica.core.data.slideshow.SlideshowSettings;
import dev.merosssany.cinematica.core.scenes.CinematicaSceneRenderer;
import dev.merosssany.cinematica.renderer.slideshow.SlideshowScreen;
import net.minecraft.client.gui.screens.Screen;

public class SlideshowScreenOpener implements CinematicaSceneRenderer<SlideshowSettings> {
    public static final String NAME = "slideshow_screen";
    
    @Override
    public Screen open(SlideshowSettings settings) {
        return new SlideshowScreen(settings);
    }
    
    @Override
    public Class<SlideshowSettings> type() {
        return SlideshowSettings.class;
    }
    
    @Override
    public String name() {
        return NAME;
    }
}
