package dev.merosssany.cinematica.core.misc;

import dev.merosssany.cinematica.core.data.slideshow.SlideshowSettings;
import dev.merosssany.cinematica.renderer.FadeState;
import dev.merosssany.cinematica.renderer.OverflowData;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public interface FadeFunction {
    boolean updateFade(GuiGraphics graphics, double delta, float progress, int width, int height, FadeState state,
                       int currentStage, SlideshowSettings settings, Font font, OverflowData data);
    
    default FadeState startingPoint() {
        return FadeState.BEFORE;
    }
}
