package com.interview.stress.analysis;

import java.util.ArrayList;
import java.util.List;

/**
 * Analyzes speech rate (words per minute estimation)
 * Too fast = anxiety, too slow = lack of confidence
 */
public class SpeechRateAnalyzer {

    private static final double PEAK_THRESHOLD = 0.03; // Energy threshold for peaks

    /**
     * Estimate speech rate using peak detection
     * Peaks in energy typically correspond to syllables
     * 
     * @param audioFrames Audio frames
     * @param sampleRate  Sample rate
     * @param frameSize   Frame size
     * @return Estimated words per minute
     */
    public double estimateSpeechRate(double[][] audioFrames, int sampleRate, int frameSize) {
        EnergyAnalyzer energyAnalyzer = new EnergyAnalyzer();

        // Detect peaks (syllables)
        List<Integer> peakIndices = new ArrayList<>();
        double previousRMS = 0;
        boolean isRising = false;

        for (int i = 0; i < audioFrames.length; i++) {
            double rms = energyAnalyzer.calculateRMS(audioFrames[i]);

            if (rms > PEAK_THRESHOLD) {
                if (rms > previousRMS && !isRising) {
                    isRising = true;
                } else if (rms < previousRMS && isRising) {
                    // Peak detected
                    peakIndices.add(i);
                    isRising = false;
                }
            }

            previousRMS = rms;
        }

        // Calculate duration
        double totalDuration = (audioFrames.length * frameSize) / (double) sampleRate;

        if (totalDuration == 0)
            return 0;

        // Estimate syllables per second
        double syllablesPerSecond = peakIndices.size() / totalDuration;

        // Average: 1.5 syllables per word, convert to words per minute
        double wordsPerMinute = (syllablesPerSecond / 1.5) * 60;

        return wordsPerMinute;
    }

    /**
     * Calculate speech rate variation score
     * Inconsistent rate indicates stress
     * 
     * @param wordsPerMinute Estimated WPM
     * @return Score 0-100 (higher = more deviation from ideal)
     */
    public double calculateSpeechRateScore(double wordsPerMinute) {
        // Ideal range: 120-150 WPM
        final double IDEAL_MIN = 120;
        final double IDEAL_MAX = 150;

        if (wordsPerMinute >= IDEAL_MIN && wordsPerMinute <= IDEAL_MAX) {
            return 0.0; // Perfect speech rate
        } else if (wordsPerMinute < IDEAL_MIN) {
            // Too slow (lack of confidence)
            double deviation = IDEAL_MIN - wordsPerMinute;
            return Math.min((deviation / IDEAL_MIN) * 100, 100);
        } else {
            // Too fast (anxiety)
            double deviation = wordsPerMinute - IDEAL_MAX;
            return Math.min((deviation / IDEAL_MAX) * 100, 100);
        }
    }

    /**
     * Determine if speech rate indicates stress
     * 
     * @param wordsPerMinute Estimated WPM
     * @return true if rate is outside normal range
     */
    public boolean isAbnormalRate(double wordsPerMinute) {
        return wordsPerMinute < 100 || wordsPerMinute > 180;
    }

    /**
     * Get speech rate category
     * 
     * @param wordsPerMinute WPM
     * @return Category description
     */
    public String getSpeechRateCategory(double wordsPerMinute) {
        if (wordsPerMinute < 100) {
            return "Too Slow";
        } else if (wordsPerMinute < 120) {
            return "Slightly Slow";
        } else if (wordsPerMinute <= 150) {
            return "Optimal";
        } else if (wordsPerMinute <= 180) {
            return "Slightly Fast";
        } else {
            return "Too Fast";
        }
    }
}
