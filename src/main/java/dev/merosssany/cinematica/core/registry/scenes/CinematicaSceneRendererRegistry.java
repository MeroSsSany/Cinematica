package dev.merosssany.cinematica.core.registry.scenes;

import dev.merosssany.cinematica.core.registry.CinematicaRegistry;
import dev.merosssany.cinematica.core.scenes.CinematicaSceneRenderer;
import dev.merosssany.cinematica.core.security.ObjectKey;

import java.util.HashMap;

public class CinematicaSceneRendererRegistry extends CinematicaRegistry<String, CinematicaSceneRenderer> {
    public CinematicaSceneRendererRegistry(ObjectKey key) {
        super(new HashMap<>(), key);
    }
    
    public void register(CinematicaSceneRenderer sceneRenderer) {
        register(sceneRenderer.name(), sceneRenderer);
    }
}
