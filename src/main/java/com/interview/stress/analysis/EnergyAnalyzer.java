package com.interview.stress.analysis;

import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;

/**
 * Analyzes voice energy/volume levels
 * Detects confidence through energy stability
 */
public class EnergyAnalyzer {

    /**
     * Calculate RMS (Root Mean Square) energy of audio samples
     * 
     * @param audioSamples Array of audio sample values
     * @return RMS energy value
     */
    public double calculateRMS(double[] audioSamples) {
        double sum = 0.0;
        for (double sample : audioSamples) {
            sum += sample * sample;
        }
        return Math.sqrt(sum / audioSamples.length);
    }

    /**
     * Analyze energy variation across audio frames
     * High variation indicates stress/nervousness
     * 
     * @param audioFrames 2D array where each row is a frame of samples
     * @return Energy instability score (0-100, higher = more unstable)
     */
    public double analyzeEnergyVariation(double[][] audioFrames) {
        DescriptiveStatistics stats = new DescriptiveStatistics();

        // Calculate RMS for each frame
        for (double[] frame : audioFrames) {
            double rms = calculateRMS(frame);
            stats.addValue(rms);
        }

        double mean = stats.getMean();
        double stdDev = stats.getStandardDeviation();

        // Coefficient of variation (normalized instability)
        double coefficientOfVariation = (stdDev / mean) * 100;

        // Cap at 100
        return Math.min(coefficientOfVariation, 100);
    }

    /**
     * Detect if voice energy is too low (lack of confidence)
     * 
     * @param audioSamples Audio samples
     * @return true if energy is below confidence threshold
     */
    public boolean isLowEnergy(double[] audioSamples) {
        double rms = calculateRMS(audioSamples);
        final double LOW_ENERGY_THRESHOLD = 0.02; // Adjust based on testing
        return rms < LOW_ENERGY_THRESHOLD;
    }

    /**
     * Get average energy level
     * 
     * @param audioFrames Audio frames
     * @return Average RMS energy
     */
    public double getAverageEnergy(double[][] audioFrames) {
        DescriptiveStatistics stats = new DescriptiveStatistics();

        for (double[] frame : audioFrames) {
            stats.addValue(calculateRMS(frame));
        }

        return stats.getMean();
    }
}
