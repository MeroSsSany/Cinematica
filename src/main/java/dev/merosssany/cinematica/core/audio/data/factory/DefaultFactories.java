package dev.merosssany.cinematica.core.audio.data.factory;

import dev.merosssany.cinematica.core.audio.data.AudioReader;
import dev.merosssany.cinematica.core.audio.data.stream.*;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public class DefaultFactories {
    public static void register() {
        AudioReader.registerFactory("mp3", "494433", new Mp3StreamFactory());
        AudioReader.registerFactory("ogg", "4F676753", new OggStreamFactory());
        AudioReader.registerFactory("oga", "4F676753", new OggStreamFactory());
        AudioReader.registerFactory("wav", "52494646", new WavStreamFactory());
        AudioReader.registerFactory("mp4", "66747970", new Mp4StreamFactory());
    }
    
    public static class WavStreamFactory implements AudioStreamFactory {
        
        @Override
        public AudioStream create(String file) throws Exception {
            return new WavStream(file);
        }
        
        @Override
        public AudioStream create(InputStream inputStream) throws Exception {
            return new WavStream(inputStream);
        }
    }
    
    public static class OggStreamFactory implements AudioStreamFactory {
        
        @Override
        public AudioStream create(String file) throws Exception {
            return new OggStream(file);
        }
        
        @Override
        public AudioStream create(InputStream inputStream) throws Exception {
            return new OggStream(inputStream);
        }
    }
    
    public static class Mp3StreamFactory implements AudioStreamFactory {
        
        @Override
        public AudioStream create(String file) throws Exception {
            return new Mp3Stream(file);
        }
        
        @Override
        public AudioStream create(InputStream inputStream) throws IOException {
            return new Mp3Stream(inputStream);
        }
    }
    
    public static class Mp4StreamFactory implements AudioStreamFactory {
        @Override
        public AudioStream create(String file) throws Exception {
            return new Mp4Stream(new FileInputStream(file));
        }
        
        @Override
        public AudioStream create(InputStream inputStream) throws Exception {
            return new Mp4Stream(inputStream);
        }
        
        @Override
        public boolean isVideo() {
            return true;
        }
    }
}
