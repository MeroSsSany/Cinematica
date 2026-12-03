package dev.merosssany.cinematica.core.registry.misc;

public class CinematicaUtils {
    public static int toHex(String text) {
        return (int) Long.parseUnsignedLong(text.replace("#", ""), 16);
    }
}
