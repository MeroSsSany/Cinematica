package dev.merosssany.cinematica.core;

public class MathUtils {
    public static int getStep(float input, int cycle, double factor) {
        return (int) ((input % (cycle - 1)) / factor);
    }
}
