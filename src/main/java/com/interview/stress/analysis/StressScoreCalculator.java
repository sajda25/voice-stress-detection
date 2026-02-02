package com.interview.stress.analysis;

/**
 * Combines all analysis metrics into final stress score
 * Uses weighted formula for accurate assessment
 */
public class StressScoreCalculator {

    // Weights for different parameters (total = 1.0)
    private static final double PITCH_WEIGHT = 0.30;
    private static final double PAUSE_WEIGHT = 0.25;
    private static final double SPEECH_RATE_WEIGHT = 0.25;
    private static final double ENERGY_WEIGHT = 0.20;

    /**
     * Calculate overall stress score
     * 
     * @param pitchVariation    Pitch variation score (0-100)
     * @param pauseFrequency    Pause frequency score (0-100)
     * @param speechRateScore   Speech rate deviation score (0-100)
     * @param energyInstability Energy instability score (0-100)
     * @return Overall stress score (0-100)
     */
    public double calculateStressScore(
            double pitchVariation,
            double pauseFrequency,
            double speechRateScore,
            double energyInstability) {

        double stressScore = (PITCH_WEIGHT * pitchVariation) +
                (PAUSE_WEIGHT * pauseFrequency) +
                (SPEECH_RATE_WEIGHT * speechRateScore) +
                (ENERGY_WEIGHT * energyInstability);

        // Ensure score is between 0-100
        return Math.max(0, Math.min(100, stressScore));
    }

    /**
     * Get stress level category
     * 
     * @param stressScore Score from 0-100
     * @return Category description
     */
    public String getStressLevel(double stressScore) {
        if (stressScore <= 30) {
            return "Calm";
        } else if (stressScore <= 60) {
            return "Mild Stress";
        } else {
            return "High Stress";
        }
    }

    /**
     * Get confidence level based on inverse of stress
     * 
     * @param stressScore Stress score (0-100)
     * @return Confidence score (0-100)
     */
    public double getConfidenceScore(double stressScore) {
        return 100 - stressScore;
    }

    /**
     * Get confidence level category
     * 
     * @param confidenceScore Confidence score (0-100)
     * @return Category description
     */
    public String getConfidenceLevel(double confidenceScore) {
        if (confidenceScore >= 70) {
            return "High Confidence";
        } else if (confidenceScore >= 40) {
            return "Moderate Confidence";
        } else {
            return "Low Confidence";
        }
    }
}
