package dev.merosssany.cinematica.core.scenes;

import dev.merosssany.cinematica.core.Cinematica;
import dev.merosssany.cinematica.core.data.CinematicaAsset;
import net.minecraft.client.gui.screens.Screen;

public interface CinematicaSceneRenderer<S extends CinematicaAsset> extends CinematicaAsset {
    Screen open(S settings);
    Class<S> type();
    
    default Screen open(String json) {
        return open(Cinematica.getGsonBuilder().create().fromJson(json, type()));
    }
}
