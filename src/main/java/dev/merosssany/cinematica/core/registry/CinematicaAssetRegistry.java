package dev.merosssany.cinematica.core.registry;

import dev.merosssany.cinematica.core.data.CinematicaAsset;
import dev.merosssany.cinematica.core.security.ObjectKey;

import java.util.HashMap;

public class CinematicaAssetRegistry<T extends CinematicaAsset> extends CinematicaRegistry<String, T> {
    public CinematicaAssetRegistry(ObjectKey key) {
        super(new HashMap<>(), key);
    }
    
    public void register(T asset) {
        super.register(asset.name(), asset);
    }
}
