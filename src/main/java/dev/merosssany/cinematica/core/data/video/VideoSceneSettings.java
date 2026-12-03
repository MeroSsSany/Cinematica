package dev.merosssany.cinematica.core.data.video;

import dev.merosssany.cinematica.core.data.CinematicaAsset;

public record VideoSceneSettings(
        String assetPath,
        String backgroundImage,
        String name
) implements CinematicaAsset {}
