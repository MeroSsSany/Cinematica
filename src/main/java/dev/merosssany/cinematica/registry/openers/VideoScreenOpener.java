package dev.merosssany.cinematica.registry.openers;

import dev.merosssany.cinematica.core.data.video.VideoSceneSettings;
import dev.merosssany.cinematica.core.scenes.CinematicaSceneRenderer;
import dev.merosssany.cinematica.renderer.slideshow.VideoScreen;
import net.minecraft.client.gui.screens.Screen;

public class VideoScreenOpener implements CinematicaSceneRenderer<VideoSceneSettings> {
    public static final String NAME = "video_screen";
    
    @Override
    public Screen open(VideoSceneSettings settings) {
        return new VideoScreen(settings);
    }
    
    @Override
    public Class<VideoSceneSettings> type() {
        return VideoSceneSettings.class;
    }
    
    @Override
    public String name() {
        return NAME;
    }
}
