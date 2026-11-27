package dev.merosssany.cinematica.core.video;

import dev.merosssany.cinematica.core.Cinematica;
import dev.merosssany.cinematica.core.audio.AudioPlayer;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.OpenCVFrameConverter;
import org.bytedeco.opencv.opencv_core.Mat;

import java.io.InputStream;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.bytedeco.opencv.global.opencv_imgproc.COLOR_BGR2RGBA;
import static org.bytedeco.opencv.global.opencv_imgproc.cvtColor;

public class VideoDecoder extends Thread {
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicBoolean ready = new AtomicBoolean(false);
    private final AtomicBoolean paused;
    private final AtomicReference<Mat> latestFrame;
    private final InputStream source;
    private final AudioPlayer audioPlayer;
    
    public VideoDecoder(AtomicReference<Mat> latestFrame, InputStream stream, boolean paused) {
        this.latestFrame = latestFrame;
        this.paused = new AtomicBoolean(paused);
        source = stream;
        audioPlayer = new AudioPlayer();
        setDaemon(true);
    }
    
    @Override
    public void run() {
        running.set(true);
        
        try (OpenCVFrameConverter.ToMat converter = new OpenCVFrameConverter.ToMat()) {
            FFmpegFrameGrabber grabber = new FFmpegFrameGrabber(source);
            grabber.start();
            Frame frame;
            
            double fps = grabber.getFrameRate();
            long frameIntervalNanos = (fps > 0.0 && fps < 1000.0)
                    ? (long) (1_000_000_000.0 / fps)
                    : 33_333_333L; // ~30 FPS fallback
            long startTimeNanos = System.nanoTime();
            long frameIndex = 0;
            
            while (running.get() && (frame = grabber.grabImage()) != null) {
                if (frame.image == null || frame.image[0] == null) {
                    continue;
                }
                
                // Wait while paused (after first frame is ready)
                while (running.get() && ready.get() && paused.get()) {
                    try {
                        Thread.sleep(10);
                    } catch (InterruptedException ignored) {
                    
                    }
                }
                
                // Compute frame time in seconds (JavaCV frame.timestamp is in microseconds)
                double frameTimeSec = (frame.timestamp > 0)
                        ? frame.timestamp / 1_000_000.0
                        : frameIndex / (fps > 0.0 ? fps : 30.0);
                
                // Pace against audio clock when streaming; fall back to wall/frame time if audio isn't streaming
                while (running.get() && !paused.get() && audioPlayer.isStreaming()) {
                    double audioTimeSec = audioPlayer.getPlaybackTimeSeconds();
                    double waitSec = frameTimeSec - audioTimeSec;
                    
                    if (waitSec <= 0.002) {
                        break;
                    }
                    
                    long sleepMillis = Math.min(20L, (long) (waitSec * 1000.0));
                    try {
                        Thread.sleep(Math.max(1L, sleepMillis));
                    } catch (InterruptedException ignored) {}
                }
                
                // If video is way behind audio (> 50 ms), skip uploading this frame
                if (audioPlayer.isStreaming() && (frameTimeSec - audioPlayer.getPlaybackTimeSeconds()) < -0.050) {
                    frameIndex++;
                    continue;
                }
                
                Mat rgbFrame = new Mat();
                cvtColor(converter.convert(frame), rgbFrame, COLOR_BGR2RGBA);
                
                Mat pre = latestFrame.getAndSet(rgbFrame);
                if (pre != null) {
                    pre.release();
                }
                
                if (!ready.get()) {
                    ready.set(true);
                    Cinematica.getLogger().info("Video Decoder is ready.");
                }
                
                frameIndex++;
                long targetTimeNanos = startTimeNanos + (frameIndex * frameIntervalNanos);
                long sleepNanos = targetTimeNanos - System.nanoTime();
                
                if (sleepNanos > 0) {
                    long millis = sleepNanos / 1_000_000L;
                    int nanos = (int) (sleepNanos % 1_000_000L);
                    try {
                        Thread.sleep(millis, nanos);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        } catch (FFmpegFrameGrabber.Exception e) {
            Cinematica.getLogger().error("Failed to read video: {}", e.getMessage(), e);
        } finally {
            Mat last = latestFrame.getAndSet(null);
            if (last != null) {
                last.release();
            }
            running.set(false);
        }
    }
    
    public void shutdown() {
        running.set(false);
        ready.set(false);
    }
    
    public boolean isRunning() {
        return running.get();
    }
    
    public boolean isReady() {
        return ready.get();
    }
    
    public void pause() {
        paused.set(true);
        audioPlayer.pause();
    }
    
    public void unpause() {
        paused.set(false);
        audioPlayer.resume();
    }
    
    public boolean isPaused() {
        return paused.get();
    }
    
    public AudioPlayer getAudioPlayer() {
        return audioPlayer;
    }
}
