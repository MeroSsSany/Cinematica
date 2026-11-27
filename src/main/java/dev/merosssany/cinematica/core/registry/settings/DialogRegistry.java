package dev.merosssany.cinematica.core.registry.settings;

import dev.merosssany.cinematica.core.data.dialog.DialogSettings;
import dev.merosssany.cinematica.core.registry.CinematicaAssetRegistry;
import dev.merosssany.cinematica.core.security.ObjectKey;

public class DialogRegistry extends CinematicaAssetRegistry<DialogSettings> {
    public DialogRegistry(ObjectKey key) {
        super(key);
    }
    
    public void register(DialogSettings resource) {
        register(resource.name(), resource);
    }
}
