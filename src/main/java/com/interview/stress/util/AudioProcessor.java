package com.interview.stress.util;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Utility class for audio processing
 * Handles loading and frame extraction
 */
public class AudioProcessor {

    private static final int FRAME_SIZE = 512; // Samples per frame

    /**
     * Load audio file and convert to frames
     * 
     * @param audioFile WAV file
     * @return 2D array of audio frames
     */
    public double[][] loadAudioFrames(File audioFile) throws IOException, UnsupportedAudioFileException {
        AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile);
        AudioFormat format = audioStream.getFormat();

        // Read all bytes
        byte[] audioBytes = audioStream.readAllBytes();
        audioStream.close();

        // Convert bytes to samples
        double[] samples = bytesToSamples(audioBytes, format);

        // Split into frames
        return splitIntoFrames(samples, FRAME_SIZE);
    }

    /**
     * Convert byte array to normalized samples (-1.0 to 1.0)
     */
    private double[] bytesToSamples(byte[] audioBytes, AudioFormat format) {
        int bytesPerSample = format.getSampleSizeInBits() / 8;
        int numSamples = audioBytes.length / bytesPerSample;
        double[] samples = new double[numSamples];

        ByteBuffer buffer = ByteBuffer.wrap(audioBytes);
        if (format.isBigEndian()) {
            buffer.order(ByteOrder.BIG_ENDIAN);
        } else {
            buffer.order(ByteOrder.LITTLE_ENDIAN);
        }

        for (int i = 0; i < numSamples; i++) {
            if (bytesPerSample == 2) {
                // 16-bit audio
                short sample = buffer.getShort();
                samples[i] = sample / 32768.0; // Normalize to -1.0 to 1.0
            } else if (bytesPerSample == 1) {
                // 8-bit audio
                byte sample = buffer.get();
                samples[i] = (sample - 128) / 128.0;
            }
        }

        return samples;
    }

    /**
     * Split samples into frames
     */
    private double[][] splitIntoFrames(double[] samples, int frameSize) {
        int numFrames = samples.length / frameSize;
        double[][] frames = new double[numFrames][frameSize];

        for (int i = 0; i < numFrames; i++) {
            System.arraycopy(samples, i * frameSize, frames[i], 0, frameSize);
        }

        return frames;
    }

    /**
     * Apply Hamming window to reduce spectral leakage
     */
    public void applyHammingWindow(double[] frame) {
        int n = frame.length;
        for (int i = 0; i < n; i++) {
            frame[i] *= 0.54 - 0.46 * Math.cos(2 * Math.PI * i / (n - 1));
        }
    }

    /**
     * Remove silence from beginning and end
     */
    public double[] trimSilence(double[] samples, double threshold) {
        int start = 0;
        int end = samples.length - 1;

        // Find start
        while (start < samples.length && Math.abs(samples[start]) < threshold) {
            start++;
        }

        // Find end
        while (end > start && Math.abs(samples[end]) < threshold) {
            end--;
        }

        int newLength = end - start + 1;
        double[] trimmed = new double[newLength];
        System.arraycopy(samples, start, trimmed, 0, newLength);

        return trimmed;
    }
}
