package dev.merosssany.cinematica.core.misc;

import com.mojang.blaze3d.platform.NativeImage;
import dev.merosssany.cinematica.core.Cinematica;
import dev.merosssany.cinematica.core.FileManager;
import dev.merosssany.cinematica.core.animation.AnimationManager;
import dev.merosssany.cinematica.core.data.slideshow.SlideshowSettings;
import dev.merosssany.cinematica.core.data.slideshow.SlideshowSlide;
import dev.merosssany.cinematica.core.registry.misc.FadeFunctionRegistry;
import dev.merosssany.cinematica.renderer.FadeState;
import dev.merosssany.cinematica.renderer.OverflowData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.io.IOException;
import java.util.Optional;

import static dev.merosssany.cinematica.core.Cinematica.getAsset;
import static dev.merosssany.cinematica.core.registry.misc.CinematicaUtils.toHex;
import static dev.merosssany.cinematica.renderer.Renderer.*;

public class DefaultFadeFunction {
    public static void register(FadeFunctionRegistry registry) {
        registry.register("swipe", new Swipe());
        registry.register("cut",  new Cut());
        registry.register("fade", new FadeInOut());
    }
    
    public static class Swipe implements FadeFunction {
        private NativeImage image;
        
        @Override
        public boolean updateFade(GuiGraphics graphics, double delta, float progress, int width, int height, FadeState state, int currentStage, SlideshowSettings settings, Font font, OverflowData data) {
            String name = "fade_function_swipe_" + currentStage;
            int nextIndex = currentStage + 1;
            ResourceLocation location = ResourceLocation.fromNamespaceAndPath(Cinematica.MODID, name);
            Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(location);
            if (nextIndex < settings.slides().length && state == FadeState.BEFORE) {
                float p = AnimationManager.easeInOutCubic(progress);
                int offset = (int) ((1-p) * width);
                SlideshowSlide next = settings.slides()[nextIndex];
                int radius = next.blurRadius();
                try {
                    if (image == null) {
                        if (resource.isEmpty()) {
                            image = NativeImage.read(getAsset(next.assetPath(), FileManager.getCinematicaFolder()));
                            blurImage(radius, image);
                            registerTexture(name, image);
                        } else {
                            image = NativeImage.read(resource.get().open());
                        }
                    }
                    
                    int imgW = image.getWidth();
                    int imgH = image.getHeight();
                    float baseScale = Math.max((float) width / imgW, (float) height / imgH);
                    boolean useKenBurns = next.kenBurns() != null && next.kenBurns().useKenBurns();
                    float zoomStart = (useKenBurns && nextIndex % 2 == 0) ? 1.1f : 1.0f;
                    float finalScale = baseScale * zoomStart;
                    
                    float panX = 0f;
                    float panY = 0f;
                    if (useKenBurns) {
                        if (next.kenBurns().panCameraHorizontally()) {
                            float extraWidth = (imgW * finalScale) - width;
                            if (extraWidth > 0) {
                                panX = (nextIndex % 2 == 0) ? (extraWidth / 2f) : -(extraWidth / 2f);
                            }
                        }
                        if (next.kenBurns().panCameraVertically()) {
                            float extraHeight = (imgH * finalScale) - height;
                            if (extraHeight > 0) {
                                panY = (nextIndex % 2 == 0) ? (extraHeight / 2f) : -(extraHeight / 2f);
                            }
                        }
                    }
                    
                    float x = offset;
                    if (nextIndex % 2 == 0) {
                        x = -width + (width * p);
                    }
                    
                    graphics.pose().pushPose();
                    graphics.pose().translate(x, 0, 500);
                    
                    if (settings.largerTextBackground()) {
                        float scale = 1.5f;
                        int textHeight = (font.lineHeight * 2) + 2;
                        int titleHeight = (int) (font.lineHeight * scale);
                        int gradientTopHeight = titleHeight + (titleHeight / 2);
                        int gradientTotalHeight = textHeight + gradientTopHeight;
                        int pYText = height - textHeight - 8;
                        int pYTitle = gradientTopHeight + titleHeight;
                        int titleColor = next.titleColor() != null && !next.titleColor().isEmpty()? toHex(next.titleColor()) : 0xFFFFFFFF;
                        String title = next.title();
                        
                        drawScaledString(font, graphics, title, width / 2, pYTitle, scale, titleColor, true);
                        graphics.fillGradient(0, height - gradientTotalHeight - 8, width, pYText, 0x00000000, 0xFF000000);
                        graphics.fill(0, pYText, width, height, 0xFF000000);
                    }
                    graphics.pose().popPose();
                    
                    float pivotX = width * next.anchor().x;
                    float pivotY = height * next.anchor().y;
                    
                    graphics.pose().pushPose();
                    graphics.pose().translate(x + pivotX + panX, pivotY + panY, 500);
                    graphics.pose().scale(finalScale, finalScale, 1.0f);
                    graphics.pose().translate(-imgW * next.anchor().x, -imgH * next.anchor().y, 0);
                    
                    graphics.blit(location, 0, 0, 0, 0, imgW, imgH, imgW, imgH);
                    if (next.tint() != null) {
                        graphics.fill(0, 0, imgW, imgH, next.tint().toHexadecimalARGB());
                    }
                    graphics.pose().popPose();
                    
                } catch (IOException e) {
                    Cinematica.getLogger().error("Failed to register texture.", e);
                }
            } else {
                if (image != null) {
                    image.close();
                    Minecraft.getInstance().getTextureManager().release(location);
                    image = null;
                }
            }
            
            return progress >= 1;
        }
        
        @Override
        public FadeState startingPoint() {
            return FadeState.AFTER;
        }
    }
    
    public static class Cut implements FadeFunction {
        @Override
        public boolean updateFade(GuiGraphics graphics, double delta, float progress, int width, int height, FadeState state, int currentStage, SlideshowSettings settings, Font font, OverflowData data) {
            return true;
        }
    }
    
    public static class FadeInOut implements FadeFunction {
        @Override
        public boolean updateFade(GuiGraphics graphics, double delta, float progress, int width, int height, FadeState state, int currentStage, SlideshowSettings settings, Font font, OverflowData data) {
            float visualAlpha = state == FadeState.AFTER? 1.0f - progress : progress;
            int alphaBits = (int) (visualAlpha * 255.0f);
            int color = (alphaBits << 24) & 0xFF000000;
            
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 500);
            graphics.fill(0, 0, width, height, color);
            graphics.pose().popPose();
            
            return progress >= 1;
        }
    }
}
