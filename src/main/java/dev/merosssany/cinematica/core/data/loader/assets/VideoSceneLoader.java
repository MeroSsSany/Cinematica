package dev.merosssany.cinematica.core.data.loader.assets;

import com.google.gson.JsonObject;
import dev.merosssany.cinematica.core.Cinematica;
import dev.merosssany.cinematica.core.data.loader.CinematicaAssetLoader;
import dev.merosssany.cinematica.core.data.loader.Validation;
import dev.merosssany.cinematica.core.data.video.VideoSceneSettings;
import dev.merosssany.cinematica.core.registry.settings.VideoSceneRegistry;
import dev.merosssany.cinematica.core.security.ObjectKey;

import java.util.Set;

public class VideoSceneLoader implements CinematicaAssetLoader<VideoSceneSettings> {
    protected VideoSceneRegistry registry;
    
    public VideoSceneLoader(ObjectKey key) {
        registry = new VideoSceneRegistry(key);
    }
    
    @Override
    public Validation validate(JsonObject object) {
        if (!object.has("name")) {
            return new Validation(false, "Missing 'name'");
        }
        
        if (!object.has("assetPath")) {
            return new Validation(false, "Missing 'assetPath'");
        }
        
        return new Validation(true, "Success");
    }
    
    @Override
    public VideoSceneSettings createFromJson(JsonObject object) {
        return Cinematica.getGsonBuilder().create().fromJson(object, VideoSceneSettings.class);
    }
    
    @Override
    public void register(VideoSceneSettings resource) {
        registry.register(resource);
    }
    
    @Override
    public VideoSceneSettings get(String name) {
        return registry.get(name);
    }
    
    @Override
    public void freeze(ObjectKey key, boolean freeze) {
        registry.setFrozen(freeze, key);
    }
    
    @Override
    public Set<String> getRegistered() {
        return registry.getRegistered();
    }
}
