package dev.merosssany.cinematica.core.registry.settings;

import dev.merosssany.cinematica.core.registry.CinematicaAssetRegistry;
import dev.merosssany.cinematica.core.security.ObjectKey;
import dev.merosssany.cinematica.core.data.scrollingtext.CreditsSettings;

public class CreditScreenRegistry extends CinematicaAssetRegistry<CreditsSettings> {
    public CreditScreenRegistry(ObjectKey key) {
        super(key);
    }
    
    public void register(CreditsSettings creditsSettings) {
        register(creditsSettings.name(), creditsSettings);
    }
}
