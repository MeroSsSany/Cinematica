package dev.merosssany.cinematica.core.audio.data;

import dev.merosssany.cinematica.core.audio.data.factory.AudioStreamFactory;
import dev.merosssany.cinematica.core.audio.data.stream.AudioStream;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HexFormat;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class AudioReader {
    private static final Map<String, AudioStreamFactory> extDecoders = new ConcurrentHashMap<>();
    private static final Map<String, AudioStreamFactory> hexDecoders = new ConcurrentHashMap<>();
    
    public static AudioStream getStreamFromFile(File file) throws Exception {
        if (file.exists() && file.isFile()) {
            String name = file.getName().toLowerCase();
            String[] dots = name.split("\\.");
            String ext = dots[dots.length-1];
            
            return extDecoders.get(ext).create(file.getAbsolutePath());
        }
        return null;
    }
    
    public static AudioStream getAudioStream(InputStream is) throws Exception {
        BufferedInputStream bis = new BufferedInputStream(is);
        bis.mark(16);
        
        byte[] header = new byte[8];
        int read = bis.readNBytes(header, 0, 8);
        bis.reset();
        
        String hex = bytesToHex(header);
        
        for (var entry : hexDecoders.entrySet()) {
            AudioStreamFactory factory = entry.getValue();
            
            if (hex.startsWith(entry.getKey())) return factory.create(bis);
            if (factory.isVideo() && read >= 8 && hex.regionMatches(8, entry.getKey(), 0, 8)) {
                return factory.create(bis);
            }
        }
        
        throw new IOException("Could not decode audio stream due to unknown header " + hex);
    }
    
    public static String bytesToHex(byte[] bytes) {
        return HexFormat.of().formatHex(bytes).toUpperCase();
    }
    
    public static void registerFactory(String ext, String header, AudioStreamFactory factory) {
        extDecoders.put(ext, factory);
        hexDecoders.put(header.toUpperCase(), factory);
    }
    
    public static Set<String> getSupportedFiles() {
        return extDecoders.keySet();
    }
}
