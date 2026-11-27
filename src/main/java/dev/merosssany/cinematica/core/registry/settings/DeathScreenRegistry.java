package dev.merosssany.cinematica.core.registry.settings;

import dev.merosssany.cinematica.core.registry.CinematicaAssetRegistry;
import dev.merosssany.cinematica.core.security.ObjectKey;
import dev.merosssany.cinematica.core.data.death.DeathScreenSettings;

public class DeathScreenRegistry extends CinematicaAssetRegistry<DeathScreenSettings> {
    public DeathScreenRegistry(ObjectKey key) {
        super(key);
    }
    
    public void register(DeathScreenSettings settings) {
        register(settings.name(), settings);
    }
}
