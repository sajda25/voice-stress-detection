package com.interview.stress.analysis;

import java.util.ArrayList;
import java.util.List;

/**
 * Detects pauses and hesitations in speech
 * Frequent/long pauses indicate nervousness
 */
public class PauseDetector {

    private static final double SILENCE_THRESHOLD = 0.01; // RMS below this = silence
    private static final int MIN_PAUSE_FRAMES = 10; // Minimum frames to count as pause

    /**
     * Detect all pauses in audio
     * 
     * @param audioFrames Audio frames
     * @param sampleRate  Sample rate (samples per second)
     * @param frameSize   Size of each frame
     * @return List of pause durations in seconds
     */
    public List<Double> detectPauses(double[][] audioFrames, int sampleRate, int frameSize) {
        List<Double> pauses = new ArrayList<>();
        EnergyAnalyzer energyAnalyzer = new EnergyAnalyzer();

        int consecutiveSilentFrames = 0;

        for (double[] frame : audioFrames) {
            double rms = energyAnalyzer.calculateRMS(frame);

            if (rms < SILENCE_THRESHOLD) {
                consecutiveSilentFrames++;
            } else {
                // End of a pause
                if (consecutiveSilentFrames >= MIN_PAUSE_FRAMES) {
                    double pauseDuration = (consecutiveSilentFrames * frameSize) / (double) sampleRate;
                    pauses.add(pauseDuration);
                }
                consecutiveSilentFrames = 0;
            }
        }

        return pauses;
    }

    /**
     * Count number of hesitations (pauses > 1 second)
     * 
     * @param pauses List of pause durations
     * @return Count of hesitations
     */
    public int countHesitations(List<Double> pauses) {
        int count = 0;
        for (double pause : pauses) {
            if (pause > 1.0) { // Pauses longer than 1 second
                count++;
            }
        }
        return count;
    }

    /**
     * Calculate pause frequency score
     * 
     * @param pauses        List of pauses
     * @param totalDuration Total audio duration in seconds
     * @return Pause frequency score (0-100, higher = more pauses)
     */
    public double calculatePauseFrequency(List<Double> pauses, double totalDuration) {
        if (totalDuration == 0)
            return 0;

        // Count significant pauses (> 0.5 seconds)
        int significantPauses = 0;
        for (double pause : pauses) {
            if (pause > 0.5) {
                significantPauses++;
            }
        }

        // Normalize to pauses per minute
        double pausesPerMinute = (significantPauses / totalDuration) * 60;

        // Convert to 0-100 scale (5+ pauses per minute = 100)
        return Math.min((pausesPerMinute / 5.0) * 100, 100);
    }

    /**
     * Get total pause time
     * 
     * @param pauses List of pauses
     * @return Total pause duration in seconds
     */
    public double getTotalPauseTime(List<Double> pauses) {
        return pauses.stream().mapToDouble(Double::doubleValue).sum();
    }
}
