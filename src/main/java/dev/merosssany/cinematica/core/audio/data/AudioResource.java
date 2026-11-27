package dev.merosssany.cinematica.core.audio.data;

import java.io.File;
import java.io.InputStream;

public record AudioResource(
        InputStream stream,
        File file
) {
    public AudioResource(InputStream stream) {
        this(stream, null);
    }
    
    public AudioResource(File file) {
        this(null, file);
    }
    
    public AudioResource() {
        this(null, null);
    }
    
    public boolean isStream() {
        return stream != null;
    }
    
    public boolean isFile() {
        return file != null;
    }
}
