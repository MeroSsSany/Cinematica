package dev.merosssany.cinematica.core.registry.settings;

import dev.merosssany.cinematica.core.data.video.VideoSceneSettings;
import dev.merosssany.cinematica.core.registry.CinematicaAssetRegistry;
import dev.merosssany.cinematica.core.security.ObjectKey;

public class VideoSceneRegistry extends CinematicaAssetRegistry<VideoSceneSettings> {
    public VideoSceneRegistry(ObjectKey key) {
        super(key);
    }
}
