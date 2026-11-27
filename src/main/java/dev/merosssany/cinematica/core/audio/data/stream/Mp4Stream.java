package dev.merosssany.cinematica.core.audio.data.stream;

import dev.merosssany.cinematica.core.Cinematica;
import dev.merosssany.cinematica.core.audio.data.AudioResource;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.FrameGrabber;
import org.slf4j.Logger;

import java.io.InputStream;
import java.nio.Buffer;
import java.nio.ShortBuffer;
import java.util.ArrayDeque;
import java.util.Deque;

import static org.bytedeco.ffmpeg.global.avutil.AV_SAMPLE_FMT_S16;

public class Mp4Stream implements AudioStream {
    protected final Logger logger = Cinematica.getLogger();
    protected AudioResource resource;
    protected FFmpegFrameGrabber grabber;
    protected boolean finished;
    protected int channels;
    protected int sampleRate;
    protected Deque<Short> pending = new ArrayDeque<>();
    
    public Mp4Stream(InputStream stream) throws FFmpegFrameGrabber.Exception {
        this.resource = new AudioResource(stream);
        openGrabber();
    }
    
    protected void openGrabber() throws FFmpegFrameGrabber.Exception {
        close();
        
        if (resource.isStream()) grabber = new FFmpegFrameGrabber(resource.stream());
        else grabber = new FFmpegFrameGrabber(resource.file());
        
        grabber.setSampleFormat(AV_SAMPLE_FMT_S16);
        grabber.start();
        
        if (grabber.getAudioStream() < 0 || grabber.getAudioChannels() <= 0) {
            channels = 1;
            sampleRate = 48000;
            finished = true;
            pending.clear();
            return;
        }
        
        channels = grabber.getAudioChannels();
        sampleRate = Math.max(1, grabber.getSampleRate());
        finished = false;
        pending.clear();
    }
    
    @Override
    public int readSamples(ShortBuffer targetBuffer) {
        if (grabber == null || finished || targetBuffer == null) return 0;
        
        int maxFrames = targetBuffer.remaining() / channels;
        if (maxFrames <= 0) return 0;
        
        int maxShorts = maxFrames * channels;
        int written = 0;
        
        // Drain buffered samples in FIFO order
        while (written < maxShorts && !pending.isEmpty()) {
            targetBuffer.put(pending.pollFirst());
            written++;
        }
        
        // Grab audio frames until targetBuffer has maxShorts samples or stream ends
        while (written < maxShorts) {
            try {
                Frame frame = grabber.grabSamples();
                if (frame == null) {
                    finished = true;
                    break;
                }
                if (frame.samples == null || frame.samples.length == 0) continue;
                
                Buffer buf = frame.samples[0];
                if (!(buf instanceof ShortBuffer buffer)) continue;
                
                while (buffer.hasRemaining()) {
                    short sample = buffer.get();
                    if (written < maxShorts) {
                        targetBuffer.put(sample);
                        written++;
                    } else {
                        pending.addLast(sample);
                    }
                }
            } catch (Exception e) {
                logger.warn(e.getMessage(), e);
                finished = true;
                break;
            }
        }
        
        return written / channels;
    }
    
    @Override
    public int getChannels() {
        return channels;
    }
    
    @Override
    public int getSampleRate() {
        return sampleRate;
    }
    
    @Override
    public boolean isFinished() {
        return finished && pending.isEmpty();
    }
    
    @Override
    public void close() throws FFmpegFrameGrabber.Exception {
        pending.clear();
        if (grabber != null) {
            try {
                grabber.close();
            } catch (FrameGrabber.Exception e) {
                logger.error(e.getMessage(), e);
            } finally {
                grabber.release();
            }
            
            grabber = null;
        }
    }
    
    @Override
    public void reset() {
        try {
            close();
            openGrabber();
        } catch (FFmpegFrameGrabber.Exception ignored) {
            finished = true;
        }
    }
}
