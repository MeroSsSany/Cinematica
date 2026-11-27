package dev.merosssany.cinematica.registry.command.types;

import dev.merosssany.cinematica.core.data.loader.assets.SlideshowLoader;
import dev.merosssany.cinematica.core.data.slideshow.SlideshowSettings;

public class SlideshowCommandType extends CinematicaAssetCommandArgs<SlideshowSettings> {
    public SlideshowCommandType() {
        super(SlideshowLoader.class);
    }
}
