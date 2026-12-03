package dev.merosssany.cinematica.core.registry.misc;

import dev.merosssany.cinematica.core.misc.FadeFunction;
import dev.merosssany.cinematica.core.registry.CinematicaRegistry;
import dev.merosssany.cinematica.core.security.ObjectKey;

import java.util.HashMap;

public class FadeFunctionRegistry extends CinematicaRegistry<String, FadeFunction> {
    public FadeFunctionRegistry(ObjectKey key) {
        super(new HashMap<>(), key);
    }
}
