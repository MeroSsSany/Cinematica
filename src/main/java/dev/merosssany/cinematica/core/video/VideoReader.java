package dev.merosssany.cinematica.core.video;

import com.mojang.blaze3d.platform.NativeImage;
import dev.merosssany.cinematica.core.audio.AudioPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.bytedeco.javacpp.BytePointer;
import org.bytedeco.opencv.opencv_core.Mat;

import java.io.*;
import java.util.concurrent.atomic.AtomicReference;

public class VideoReader implements Closeable {
    protected final AtomicReference<Mat> latestFrame = new AtomicReference<>(null);
    protected final VideoDecoder decoder;
    protected DynamicTexture texture;
    protected int width, height;
    
    protected VideoReader(InputStream stream, boolean paused) {
        decoder = new VideoDecoder(latestFrame, stream, paused);
    }
    
    public static VideoReader create(ResourceLocation location, boolean paused) throws IOException {
        return new VideoReader(Minecraft.getInstance().getResourceManager().open(location), paused);
    }
    
    public static VideoReader create(File file, boolean paused) throws FileNotFoundException {
        return new VideoReader(new FileInputStream(file), paused);
    }
    
    public static VideoReader create(InputStream stream, boolean paused) throws IOException {
        return new VideoReader(stream, paused);
    }
    
    public void start() {
        decoder.start();
    }
    
    public boolean isRunning() {
        return decoder.isRunning();
    }
    
    public void shutdown() {
        decoder.shutdown();
    }
    
    public DynamicTexture update() {
        Mat rgbaMat = latestFrame.getAndSet(null);
        if (rgbaMat == null) {
            return texture;
        }
        
        try {
            if (rgbaMat.isNull() || rgbaMat.empty()) {
                return texture;
            }
            
            int frameW = rgbaMat.cols();
            int frameH = rgbaMat.rows();
            if (frameW <= 0 || frameH <= 0) {
                return texture;
            }
            
            if (texture == null || frameW != width || frameH != height) {
                if (texture != null) {
                    texture.close();
                }
                width = frameW;
                height = frameH;
                
                NativeImage image = new NativeImage(NativeImage.Format.RGBA, width, height, false);
                texture = new DynamicTexture(image);
            }
            
            NativeImage pixels = texture.getPixels();
            if (pixels != null) {
                byte[] rowBuffer = new byte[frameW * 4];
                for (int y = 0; y < frameH; y++) {
                    BytePointer rowPtr = rgbaMat.ptr(y);
                    if (rowPtr == null || rowPtr.isNull()) {
                        System.out.println("ERROR: rowPtr is null");
                        return texture;
                    }
                    rowPtr.get(rowBuffer, 0, rowBuffer.length);
                    for (int x = 0; x < frameW; x++) {
                        int idx = x * 4;
                        int r = rowBuffer[idx] & 0xFF;
                        int g = rowBuffer[idx + 1] & 0xFF;
                        int b = rowBuffer[idx + 2] & 0xFF;
                        int a = rowBuffer[idx + 3] & 0xFF;
                        int abgr = (a << 24) | (b << 16) | (g << 8) | r;
                        pixels.setPixelRGBA(x, y, abgr);
                    }
                }
                texture.upload();
            }
            
            return texture;
        } finally {
            rgbaMat.release();
        }
    }
    
    public boolean isReady() {
        return decoder.isReady();
    }
    
    public void pause() {
        decoder.pause();
    }
    
    public void unpause() {
        decoder.unpause();
    }
    
    public boolean isPaused() {
        return decoder.isPaused();
    }
    
    @Override
    public void close() throws IOException {
        texture.close();
        decoder.shutdown();
    }
    
    public AudioPlayer getAudioPlayer() {
        return decoder.getAudioPlayer();
    }
}