package dev.merosssany.cinematica.registry.command.types;

import dev.merosssany.cinematica.core.data.loader.assets.VideoSceneLoader;
import dev.merosssany.cinematica.core.data.video.VideoSceneSettings;

public class VideoSceneCommandType extends CinematicaAssetCommandArgs<VideoSceneSettings> {
    public VideoSceneCommandType() {
        super(VideoSceneLoader.class);
    }
}
