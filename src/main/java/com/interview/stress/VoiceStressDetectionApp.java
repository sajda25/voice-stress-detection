package com.interview.stress;

import com.interview.stress.ui.MainFrame;
import javax.swing.*;

/**
 * Main Application Entry Point
 * Voice Stress Detection System for Interview Practice
 */
public class VoiceStressDetectionApp {

    public static void main(String[] args) {
        // Set system look and feel for better UI
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Launch GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
