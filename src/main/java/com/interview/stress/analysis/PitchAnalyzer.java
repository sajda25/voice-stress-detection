package com.interview.stress.analysis;

import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;
import org.apache.commons.math3.complex.Complex;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Detects pitch variation using Zero Crossing Rate (ZCR) and Autocorrelation
 * High pitch fluctuation indicates nervousness/stress
 */
public class PitchAnalyzer {

    private static final int SAMPLE_RATE = 16000;
    private static final int FRAME_SIZE = 512;
    private List<Double> pitchValues = new ArrayList<>();

    /**
     * Analyze pitch from audio file using autocorrelation method
     * 
     * @param audioFile WAV file to analyze
     * @return Pitch variation score (0-100, higher = more variation)
     */
    public double analyzePitchVariation(File audioFile) {
        pitchValues.clear();

        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile);
            AudioFormat format = audioStream.getFormat();

            byte[] audioBytes = audioStream.readAllBytes();
            audioStream.close();

            double[] samples = bytesToSamples(audioBytes, format);

            // Extract pitch from frames
            for (int i = 0; i + FRAME_SIZE < samples.length; i += FRAME_SIZE / 2) {
                double[] frame = new double[FRAME_SIZE];
                System.arraycopy(samples, i, frame, 0, FRAME_SIZE);

                double pitch = detectPitchAutocorrelation(frame, SAMPLE_RATE);
                if (pitch > 0) {
                    pitchValues.add(pitch);
                }
            }

            return calculatePitchVariationScore();

        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    /**
     * Detect pitch using autocorrelation method
     * 
     * @param frame      Audio frame
     * @param sampleRate Sample rate
     * @return Detected pitch in Hz, or -1 if no pitch detected
     */
    private double detectPitchAutocorrelation(double[] frame, int sampleRate) {
        int minLag = sampleRate / 500; // Max 500 Hz
        int maxLag = sampleRate / 50; // Min 50 Hz

        // Calculate autocorrelation
        double[] autocorr = new double[maxLag + 1];
        for (int lag = minLag; lag <= maxLag; lag++) {
            double sum = 0;
            for (int i = 0; i < frame.length - lag; i++) {
                sum += frame[i] * frame[i + lag];
            }
            autocorr[lag] = sum;
        }

        // Find the peak (highest correlation after minLag)
        int peakLag = minLag;
        double peakValue = autocorr[minLag];

        for (int lag = minLag + 1; lag <= maxLag; lag++) {
            if (autocorr[lag] > peakValue) {
                peakValue = autocorr[lag];
                peakLag = lag;
            }
        }

        // Convert lag to frequency
        if (peakValue > 0) {
            return (double) sampleRate / peakLag;
        }

        return -1; // No pitch detected
    }

    /**
     * Convert byte array to normalized samples
     */
    private double[] bytesToSamples(byte[] audioBytes, AudioFormat format) {
        int bytesPerSample = format.getSampleSizeInBits() / 8;
        int numSamples = audioBytes.length / bytesPerSample;
        double[] samples = new double[numSamples];

        for (int i = 0; i < numSamples; i++) {
            if (bytesPerSample == 2) {
                // 16-bit audio (little-endian)
                int low = audioBytes[i * 2] & 0xFF;
                int high = audioBytes[i * 2 + 1];
                short sample = (short) ((high << 8) | low);
                samples[i] = sample / 32768.0;
            } else if (bytesPerSample == 1) {
                // 8-bit audio
                byte sample = audioBytes[i];
                samples[i] = (sample - 128) / 128.0;
            }
        }

        return samples;
    }

    /**
     * Calculate pitch variation score from collected pitch values
     * 
     * @return Score from 0-100
     */
    private double calculatePitchVariationScore() {
        if (pitchValues.isEmpty()) {
            return 0.0;
        }

        DescriptiveStatistics stats = new DescriptiveStatistics();
        for (double pitch : pitchValues) {
            stats.addValue(pitch);
        }

        double mean = stats.getMean();
        double stdDev = stats.getStandardDeviation();

        // Coefficient of variation (measures relative variability)
        double coefficientOfVariation = (stdDev / mean) * 100;

        // Normalize to 0-100 scale
        // Typical variation: 5-15% for calm, 20-40%+ for stressed
        double normalizedScore = (coefficientOfVariation / 40.0) * 100;

        return Math.min(normalizedScore, 100);
    }

    /**
     * Get average pitch
     * 
     * @return Average pitch in Hz
     */
    public double getAveragePitch() {
        if (pitchValues.isEmpty())
            return 0.0;

        DescriptiveStatistics stats = new DescriptiveStatistics();
        pitchValues.forEach(stats::addValue);
        return stats.getMean();
    }

    /**
     * Get pitch standard deviation
     * 
     * @return Standard deviation of pitch
     */
    public double getPitchStdDev() {
        if (pitchValues.isEmpty())
            return 0.0;

        DescriptiveStatistics stats = new DescriptiveStatistics();
        pitchValues.forEach(stats::addValue);
        return stats.getStandardDeviation();
    }

    /**
     * Get all detected pitch values
     * 
     * @return List of pitch values in Hz
     */
    public List<Double> getPitchValues() {
        return new ArrayList<>(pitchValues);
    }
}
