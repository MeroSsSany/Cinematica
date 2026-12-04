package dev.merosssany.cinematica.data.preloading;

import dev.merosssany.cinematica.core.FileManager;
import dev.merosssany.cinematica.core.data.slideshow.SlideshowSettings;
import dev.merosssany.cinematica.core.data.slideshow.SlideshowSlide;
import dev.merosssany.cinematica.core.video.VideoReader;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static dev.merosssany.cinematica.core.Cinematica.getAsset;

public class Preloader {
    public static List<VideoReader> preloadVideos(SlideshowSettings settings) throws IOException {
        ArrayList<VideoReader> readers = new ArrayList<>();
        for (SlideshowSlide slide : settings.slides()) {
            if (slide.assetPath().endsWith(".mp4")) {
                VideoReader reader = VideoReader.create(getAsset(slide.assetPath(), FileManager.getCinematicaFolder()), true);
                reader.start();
                readers.add(reader);
            }
        }
        return readers;
    }
    
    public static boolean isReady(List<VideoReader> readers) {
        boolean ready = true;
        for (VideoReader reader : readers) {
            if (!reader.isReady()) {
                ready = false;
                break;
            }
        }
        return ready;
    }
    
    public static int getNumberFinished(List<VideoReader> readers) {
        int finished = 0;
        for (VideoReader reader : readers) {
            if (reader.isReady()) {
                finished++;
            }
        }
        return finished;
    }
}
