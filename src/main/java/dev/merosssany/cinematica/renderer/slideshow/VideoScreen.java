package dev.merosssany.cinematica.renderer.slideshow;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.merosssany.cinematica.core.Cinematica;
import dev.merosssany.cinematica.core.FileManager;
import dev.merosssany.cinematica.core.audio.AudioThread;
import dev.merosssany.cinematica.core.data.RGBA;
import dev.merosssany.cinematica.core.data.rendering.TextureInfo;
import dev.merosssany.cinematica.core.data.video.VideoSceneSettings;
import dev.merosssany.cinematica.core.video.VideoReader;
import dev.merosssany.cinematica.renderer.Renderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.InputStream;

import static dev.merosssany.cinematica.core.Cinematica.debug;
import static dev.merosssany.cinematica.core.Cinematica.getAsset;
import static dev.merosssany.cinematica.core.MathUtils.getStep;
import static dev.merosssany.cinematica.event.ClientEvents.getTicks;
import static dev.merosssany.cinematica.renderer.Renderer.registerTexture;

public class VideoScreen extends Screen {
    public static final ResourceLocation VIDEO = ResourceLocation.fromNamespaceAndPath("cinematica", "slideshow_video");
    public static final ResourceLocation LOADING_BG = ResourceLocation.fromNamespaceAndPath("cinematica", "slideshow_video_loading_background");
    public static final RGBA TINT = new RGBA(0f, 0f, 0f, 1f);
    
    protected final VideoSceneSettings settings;
    private TextureInfo bgTex;
    protected VideoReader reader;
    protected AudioThread audioThread;
    private DynamicTexture registeredTexture;
    private boolean playing;
    private final float secStarted;
    private float decoderStarted = 0;
    private float audioStarted = 0;
    private float playbackStarted = 0;
    private String error;
    
    public VideoScreen(VideoSceneSettings settings) {
        super(Component.literal("Video Screen"));
        this.settings = settings;
        secStarted = (float) getTicks() / 20;
        try {
            String path = settings.backgroundImage();
            if (path != null && !path.isEmpty()) bgTex = registerTexture(LOADING_BG, getAsset(path, FileManager.getCinematicaFolder()));
            
            InputStream asset = getAsset(settings.assetPath(), FileManager.getCinematicaFolder());
            reader = VideoReader.create(asset, true);
            audioThread = new AudioThread(reader.getAudioPlayer(), () -> audioThread.shutdown());
            reader.start();
            
            audioThread.start();
            audioThread.startStream(getAsset(settings.assetPath(), FileManager.getCinematicaFolder()));
            audioThread.pause();
            
        } catch (IOException e) {
            Cinematica.getLogger().error("Failed to load video screen settings", e);
            error = e.getMessage();
        }
    }
    
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        minecraft =  Minecraft.getInstance();
        graphics.fill(0, 0, this.width, this.height, 0xFF000000);
        if (reader == null) {
            return;
        }
        
        float totalTicks = getTicks() + partialTick;
        float seconds = totalTicks / 20;
        int step = getStep(seconds, 3, 0.25f);
        String  dots = ".".repeat(Math.min(3, step));
        
        if (audioStarted == 0 && audioThread.isReady()) audioStarted = seconds;
        if (decoderStarted == 0 && reader.isReady()) decoderStarted = seconds;
        if (playbackStarted == 0 && playing) playbackStarted = seconds;
        
        if (debug) {
            if (!reader.isReady())
                graphics.drawString(font, "Waiting for Video Decoder" + dots, 0, 0, 0xFFFFFF);
            else graphics.drawString(font, "Decoder started in " + (decoderStarted - secStarted) + "s", 0, 0, 0xFFFFFF);
            if (!audioThread.isReady())
                graphics.drawString(font, "Waiting for Audio" + dots, 0, font.lineHeight, 0xFFFFFF);
            else graphics.drawString(font, "Audio started in " + (audioStarted - secStarted) + "s", 0, font.lineHeight, 0xFFFFFF);
            if (audioThread.getPlayer().isStreaming()) {
                graphics.drawString(font, "Audio is streaming", 0, font.lineHeight * 2, 0xFFFFFF);
            } else graphics.drawString(font, "Audio is not streaming", 0, font.lineHeight * 2, 0xFFFFFF);
            if (!playing)
                graphics.drawString(font, "Video is waiting" + dots, 0, font.lineHeight * 3, 0xFFFFFF);
            else graphics.drawString(font, "Video started in " + (playbackStarted - secStarted) + "s", 0, font.lineHeight * 3, 0xFFFFFF);
            
            if (audioThread.isPaused())
                graphics.drawString(font, "Audio is paused", 0, font.lineHeight * 4, 0xFFFFFF);
            else graphics.drawString(font, "Audio is not paused", 0, font.lineHeight * 4, 0xFFFFFF);
            if (reader.isPaused())
                graphics.drawString(font, "Video is paused", 0, font.lineHeight * 5, 0xFFFFFF);
            else graphics.drawString(font,  "Video is not paused", 0, font.lineHeight * 5, 0xFFFFFF);
        }
        
        if (playing && !reader.isRunning()) {
            Renderer.drawScaledString(font,graphics, "Thanks for Watching!", width / 2, (int) (height / 2.25f), 3, 0xFFFFFF, true);
            graphics.drawCenteredString(font, "Presented "+settings.name()+" using Cinematica.", width / 2, (height / 2) + (font.lineHeight * 5), 0xFFFFFF);
            graphics.drawString(font, "Press ESC to close", 0, height - font.lineHeight, 0xFFFFFF);
            return;
        }
        
        if (error != null && !error.isEmpty()) {
            graphics.drawCenteredString(font, error, width / 2, (height / 2) - (font.lineHeight / 2), 0xFF0000);
            return;
        }
        
        // Loading
        if (!reader.isReady() || !audioThread.isReady()) {
            if (bgTex != null && !bgTex.isEmpty()) {
                float width = bgTex.width();
                float height = bgTex.height();
                float scale = Math.max(this.width / width, this.height / height);
                PoseStack pose = graphics.pose();
                
                pose.pushPose();
                pose.scale(scale, scale, 1f);
                graphics.blit(LOADING_BG, 0, 0, 0, 0, (int) width, (int) height);
                graphics.fill(0, 0, (int) width, (int) height, TINT.toHexadecimalARGB());
                pose.popPose();
            }
            
            float scale = 1.5f;
            String loading = switch (step) {
                case 0 -> "Ooo";
                case 1 -> "oOo";
                case 2 -> "ooO";
                default -> "ooo";
            };
            int y = (int) (height - (font.lineHeight * scale));
            
            graphics.drawString(font, "Waiting for video " + (!audioThread.isReady()? "and audio " : "") + "to load...", 0, y - font.lineHeight, 0xFFFFFF);
            graphics.drawCenteredString(font, settings.name(), width / 2, height / 2, 0xFFFFFF);
            Renderer.drawScaledString(font, graphics, loading, 0, y, scale, 0xFFFFFF, false);
            Renderer.drawScaledString(font, graphics, "Loading"+dots, (int) ((font.width("OOO") * scale) + 5), y, scale, 0xFFFFFF, false);
            
            return;
        } else if (!playing) {
            reader.unpause();
            audioThread.unpause();
            playing = true;
            if (bgTex != null) bgTex.texture().close();
            Minecraft.getInstance().getTextureManager().release(LOADING_BG);
        }
        
        DynamicTexture texture = reader.update();
        if (texture == null) return;
        
        if (texture != registeredTexture) {
            if (registeredTexture != null) {
                Minecraft.getInstance().getTextureManager().release(VIDEO);
            }
            Minecraft.getInstance().getTextureManager().register(VIDEO, texture);
            registeredTexture = texture;
        }
        
        NativeImage image = texture.getPixels();
        int texW = image.getWidth();
        int texH = image.getHeight();
        
        PoseStack pose = graphics.pose();
        float scale = Math.max(width / (float) texW, height / (float) texH);
        
        pose.pushPose();
        pose.scale(scale, scale, 1f);
        
        graphics.blit(
                VIDEO,
                0, 0,
                0, 0,
                texW, texH,
                texW, texH
        );
        
        pose.popPose();
    }
    
    @Override
    public void removed() {
        audioThread.shutdown();
        if (reader != null) {
            try {
                reader.close();
            } catch (Exception e) {
                Cinematica.getLogger().error("Failed to close video reader", e);
            }
            reader = null;
        }
        Minecraft.getInstance().getTextureManager().release(VIDEO);
        registeredTexture = null;
        super.removed();
    }
}