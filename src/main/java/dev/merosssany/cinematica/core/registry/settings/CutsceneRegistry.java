package dev.merosssany.cinematica.core.registry.settings;

import dev.merosssany.cinematica.core.data.cutscene.CutsceneSettings;
import dev.merosssany.cinematica.core.registry.CinematicaAssetRegistry;
import dev.merosssany.cinematica.core.security.ObjectKey;

public class CutsceneRegistry extends CinematicaAssetRegistry<CutsceneSettings> {
    public CutsceneRegistry(ObjectKey key) {
        super(key);
    }
    
    public void register(CutsceneSettings settings) {
        register(settings.name(), settings);
    }
}
