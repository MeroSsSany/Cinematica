package dev.merosssany.cinematica.core.animation;

public class AnimationManager {
    public static float easeInOutCubic(float t) {
        float clamped = Math.max(0.0f, Math.min(1.0f, t));
        if (clamped < 0.5f) {
            return 4.0f * clamped * clamped * clamped;
        }
        float f = -2.0f * clamped + 2.0f;
        return 1.0f - (f * f * f) / 2.0f;
    }
}
