package com.interview.stress.feedback;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates human-friendly feedback based on analysis results
 * Provides actionable suggestions for improvement
 */
public class FeedbackGenerator {

    /**
     * Generate comprehensive feedback
     * 
     * @param pitchVariation    Pitch variation score (0-100)
     * @param pauseFrequency    Pause frequency score (0-100)
     * @param speechRate        Words per minute
     * @param energyInstability Energy instability score (0-100)
     * @param stressScore       Overall stress score (0-100)
     * @return List of feedback messages
     */
    public List<String> generateFeedback(
            double pitchVariation,
            double pauseFrequency,
            double speechRate,
            double energyInstability,
            double stressScore) {

        List<String> feedback = new ArrayList<>();

        // Overall assessment
        if (stressScore <= 30) {
            feedback.add("✓ Excellent! You appear calm and confident.");
        } else if (stressScore <= 60) {
            feedback.add("⚠ Mild stress detected. Room for improvement.");
        } else {
            feedback.add("✗ High stress detected. Let's work on this.");
        }

        // Pitch-specific feedback
        if (pitchVariation > 60) {
            feedback.add("• Your pitch fluctuated significantly - take deep breaths before answering.");
        } else if (pitchVariation > 30) {
            feedback.add("• Minor pitch variations detected - try to stay relaxed.");
        } else {
            feedback.add("• Your pitch was stable - good control!");
        }

        // Pause-specific feedback
        if (pauseFrequency > 60) {
            feedback.add("• Too many hesitations - practice your answers beforehand.");
        } else if (pauseFrequency > 30) {
            feedback.add("• Some unnecessary pauses - think through answers first.");
        } else {
            feedback.add("• Your pauses were well-balanced - natural flow!");
        }

        // Speech rate feedback
        if (speechRate < 100) {
            feedback.add("• You spoke too slowly - try to be more energetic.");
        } else if (speechRate < 120) {
            feedback.add("• Speech rate slightly slow - add a bit more pace.");
        } else if (speechRate <= 150) {
            feedback.add("• Perfect speech rate - easy to follow!");
        } else if (speechRate <= 180) {
            feedback.add("• Speaking a bit fast - slow down slightly.");
        } else {
            feedback.add("• You spoke too fast - take your time and breathe.");
        }

        // Energy feedback
        if (energyInstability > 60) {
            feedback.add("• Inconsistent voice energy - maintain steady volume.");
        } else if (energyInstability > 30) {
            feedback.add("• Some energy fluctuation - try to stay consistent.");
        } else {
            feedback.add("• Consistent voice energy - sounds professional!");
        }

        // Overall suggestion
        if (stressScore > 60) {
            feedback.add("\n💡 TIP: Practice with the STAR method and record yourself multiple times.");
        } else if (stressScore > 30) {
            feedback.add("\n💡 TIP: You're doing well! Keep practicing to build more confidence.");
        } else {
            feedback.add("\n💡 TIP: Great job! You're ready for your interview.");
        }

        return feedback;
    }

    /**
     * Generate summary feedback
     * 
     * @param stressScore Stress score
     * @return Summary message
     */
    public String generateSummary(double stressScore) {
        if (stressScore <= 30) {
            return "You sound confident and well-prepared!";
        } else if (stressScore <= 60) {
            return "Good effort! A bit more practice will help.";
        } else {
            return "High stress detected. Take deep breaths and practice more.";
        }
    }
}
