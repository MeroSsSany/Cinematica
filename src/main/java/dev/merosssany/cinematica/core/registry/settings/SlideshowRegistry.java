package dev.merosssany.cinematica.core.registry.settings;

import dev.merosssany.cinematica.core.registry.CinematicaAssetRegistry;
import dev.merosssany.cinematica.core.security.ObjectKey;
import dev.merosssany.cinematica.core.data.slideshow.SlideshowSettings;

public class SlideshowRegistry extends CinematicaAssetRegistry<SlideshowSettings> {
    public SlideshowRegistry(ObjectKey key) {
        super(key);
    }
    
    public void register(SlideshowSettings settings) {
        register(settings.name(), settings);
    }
}
