package dev.merosssany.cinematica.registry.command.types;

import dev.merosssany.cinematica.core.data.death.DeathScreenSettings;
import dev.merosssany.cinematica.core.data.loader.assets.DeathScreenLoader;

public class DeathScreenCommandType extends CinematicaAssetCommandArgs<DeathScreenSettings> {
    public DeathScreenCommandType() {
        super(DeathScreenLoader.class);
    }
}
