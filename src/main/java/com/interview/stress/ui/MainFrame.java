package com.interview.stress.ui;

import com.interview.stress.audio.AudioRecorder;
import com.interview.stress.analysis.*;
import com.interview.stress.feedback.FeedbackGenerator;
import com.interview.stress.util.AudioProcessor;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.File;
import java.util.List;

/**
 * Enhanced Main GUI Frame for Voice Stress Detection System
 * Professional styling with visualizations
 */
public class MainFrame extends JFrame {

    // Color Scheme
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private static final Color WARNING_COLOR = new Color(243, 156, 18);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color PANEL_COLOR = Color.WHITE;

    private AudioRecorder recorder;
    private JButton recordButton;
    private JButton stopButton;
    private JButton analyzeButton;
    private JButton clearButton;
    private JTextArea resultsArea;
    private JLabel statusLabel;
    private JProgressBar progressBar;
    private JPanel chartPanel;
    private JLabel recordingTimeLabel;
    private Timer recordingTimer;
    private int recordingSeconds = 0;

    private File currentRecording;

    public MainFrame() {
        recorder = new AudioRecorder();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Voice Stress Detection - Interview Practice Coach");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 650));

        // Main panel with background color
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header Panel
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Center panel - split between controls and results
        JSplitPane centerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        centerSplit.setDividerLocation(600);
        centerSplit.setBackground(BACKGROUND_COLOR);

        // Left: Control and Chart Panel
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBackground(BACKGROUND_COLOR);
        leftPanel.add(createControlPanel(), BorderLayout.NORTH);
        leftPanel.add(createChartPanel(), BorderLayout.CENTER);

        // Right: Results Panel
        JPanel rightPanel = createResultsPanel();

        centerSplit.setLeftComponent(leftPanel);
        centerSplit.setRightComponent(rightPanel);

        mainPanel.add(centerSplit, BorderLayout.CENTER);

        // Bottom: Status panel
        mainPanel.add(createStatusPanel(), BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("🎙️ Voice Stress Detection System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("AI-Powered Interview Practice Coach");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(236, 240, 241));

        JPanel titlePanel = new JPanel(new BorderLayout(5, 5));
        titlePanel.setBackground(PRIMARY_COLOR);
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(subtitleLabel, BorderLayout.CENTER);

        recordingTimeLabel = new JLabel("00:00");
        recordingTimeLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        recordingTimeLabel.setForeground(Color.WHITE);
        recordingTimeLabel.setVisible(false);

        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(recordingTimeLabel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createControlPanel() {
        JPanel controlPanel = new JPanel(new GridBagLayout());
        controlPanel.setBackground(PANEL_COLOR);
        controlPanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder(BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                        "Recording Controls", TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 14), PRIMARY_COLOR),
                new EmptyBorder(15, 15, 15, 15)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.weightx = 1.0;

        // Record Button
        recordButton = createStyledButton("🔴 Start Recording", DANGER_COLOR);
        recordButton.addActionListener(e -> startRecording());
        gbc.gridx = 0;
        gbc.gridy = 0;
        controlPanel.add(recordButton, gbc);

        // Stop Button
        stopButton = createStyledButton("⏹ Stop Recording", new Color(127, 140, 141));
        stopButton.setEnabled(false);
        stopButton.addActionListener(e -> stopRecording());
        gbc.gridy = 1;
        controlPanel.add(stopButton, gbc);

        // Analyze Button
        analyzeButton = createStyledButton("📊 Analyze Voice", PRIMARY_COLOR);
        analyzeButton.setEnabled(false);
        analyzeButton.addActionListener(e -> analyzeRecording());
        gbc.gridy = 2;
        controlPanel.add(analyzeButton, gbc);

        // Clear Button
        clearButton = createStyledButton("🗑️ Clear Results", new Color(149, 165, 166));
        clearButton.addActionListener(e -> clearResults());
        gbc.gridy = 3;
        controlPanel.add(clearButton, gbc);

        // Instructions
        JTextArea instructions = new JTextArea(
                "📝 Instructions:\n\n" +
                        "1. Click 'Start Recording'\n" +
                        "2. Speak clearly (10-30 sec)\n" +
                        "3. Click 'Stop Recording'\n" +
                        "4. Click 'Analyze Voice'\n" +
                        "5. Review your results\n\n" +
                        "💡 Tip: Answer interview questions\n" +
                        "for best results!");
        instructions.setEditable(false);
        instructions.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        instructions.setBackground(new Color(236, 240, 241));
        instructions.setBorder(new EmptyBorder(10, 10, 10, 10));
        instructions.setLineWrap(true);
        instructions.setWrapStyleWord(true);

        gbc.gridy = 4;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        controlPanel.add(instructions, gbc);

        return controlPanel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(200, 45));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(bgColor.brighter());
                }
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private JPanel createChartPanel() {
        chartPanel = new JPanel(new BorderLayout());
        chartPanel.setBackground(PANEL_COLOR);
        chartPanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder(BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                        "Analysis Visualization", TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 14), PRIMARY_COLOR),
                new EmptyBorder(10, 10, 10, 10)));

        JLabel placeholder = new JLabel("Chart will appear after analysis", SwingConstants.CENTER);
        placeholder.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        placeholder.setForeground(Color.GRAY);
        chartPanel.add(placeholder, BorderLayout.CENTER);

        return chartPanel;
    }

    private JPanel createResultsPanel() {
        JPanel resultsPanel = new JPanel(new BorderLayout(5, 5));
        resultsPanel.setBackground(PANEL_COLOR);
        resultsPanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder(BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                        "Detailed Analysis Results", TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 14), PRIMARY_COLOR),
                new EmptyBorder(10, 10, 10, 10)));

        resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        resultsArea.setLineWrap(true);
        resultsArea.setWrapStyleWord(true);
        resultsArea.setBackground(new Color(250, 250, 250));
        resultsArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        resultsArea.setText("Ready to analyze your voice...\n\n" +
                "Record yourself answering an interview question,\n" +
                "then click 'Analyze Voice' to get detailed feedback.");

        JScrollPane scrollPane = new JScrollPane(resultsArea);
        scrollPane.setBorder(null);
        resultsPanel.add(scrollPane, BorderLayout.CENTER);

        return resultsPanel;
    }

    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout(10, 10));
        statusPanel.setBackground(PANEL_COLOR);
        statusPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        statusLabel = new JLabel("🟢 Ready to record...");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        statusLabel.setForeground(SUCCESS_COLOR);

        progressBar = new JProgressBar();
        progressBar.setIndeterminate(false);
        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(200, 20));

        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(progressBar, BorderLayout.CENTER);

        return statusPanel;
    }

    private void clearResults() {
        resultsArea.setText("Ready to analyze your voice...\n\n" +
                "Record yourself answering an interview question,\n" +
                "then click 'Analyze Voice' to get detailed feedback.");
        chartPanel.removeAll();
        JLabel placeholder = new JLabel("Chart will appear after analysis", SwingConstants.CENTER);
        placeholder.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        placeholder.setForeground(Color.GRAY);
        chartPanel.add(placeholder, BorderLayout.CENTER);
        chartPanel.revalidate();
        chartPanel.repaint();
    }

    private void startRecording() {
        try {
            String fileName = "recordings/recording_" + System.currentTimeMillis() + ".wav";
            new File("recordings").mkdirs();

            recorder.startRecording(fileName);
            currentRecording = new File(fileName);

            recordButton.setEnabled(false);
            stopButton.setEnabled(true);
            analyzeButton.setEnabled(false);
            recordButton.setBackground(new Color(127, 140, 141));
            stopButton.setBackground(DANGER_COLOR);

            statusLabel.setText("🔴 Recording in progress...");
            statusLabel.setForeground(DANGER_COLOR);
            resultsArea.setText("🎤 RECORDING IN PROGRESS\n\n" +
                    "Speak clearly and naturally...\n" +
                    "Answer your interview question with confidence.\n\n" +
                    "Recording will be analyzed for:\n" +
                    "• Pitch variation\n" +
                    "• Speech rate\n" +
                    "• Pauses and hesitations\n" +
                    "• Voice energy levels\n");

            // Start recording timer
            recordingSeconds = 0;
            recordingTimeLabel.setVisible(true);
            recordingTimer = new Timer(1000, e -> {
                recordingSeconds++;
                int minutes = recordingSeconds / 60;
                int seconds = recordingSeconds % 60;
                recordingTimeLabel.setText(String.format("%02d:%02d", minutes, seconds));
            });
            recordingTimer.start();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error starting recording: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void stopRecording() {
        recorder.stopRecording();

        if (recordingTimer != null) {
            recordingTimer.stop();
        }
        recordingTimeLabel.setVisible(false);

        recordButton.setEnabled(true);
        recordButton.setBackground(DANGER_COLOR);
        stopButton.setEnabled(false);
        stopButton.setBackground(new Color(127, 140, 141));
        analyzeButton.setEnabled(true);

        statusLabel.setText("✅ Recording saved (" + recordingSeconds + " seconds). Click 'Analyze Voice' to continue.");
        statusLabel.setForeground(SUCCESS_COLOR);
        resultsArea.setText("✅ Recording Complete!\n\n" +
                "Duration: " + recordingSeconds + " seconds\n" +
                "File: " + currentRecording.getName() + "\n\n" +
                "Click 'Analyze Voice' to get your stress assessment\n" +
                "and personalized feedback.");
    }

    private void analyzeRecording() {
        if (currentRecording == null || !currentRecording.exists()) {
            JOptionPane.showMessageDialog(this,
                    "No recording found to analyze!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Show progress
        progressBar.setIndeterminate(true);
        progressBar.setString("Analyzing...");
        statusLabel.setText("⏳ Analyzing voice patterns...");
        statusLabel.setForeground(WARNING_COLOR);
        analyzeButton.setEnabled(false);
        resultsArea.setText("🔍 ANALYZING YOUR VOICE\n\n" +
                "Please wait while we process your recording...\n\n" +
                "⏳ Extracting audio features\n" +
                "⏳ Detecting pitch variations\n" +
                "⏳ Analyzing speech patterns\n" +
                "⏳ Computing stress score\n" +
                "⏳ Generating feedback\n");

        // Run analysis in background thread
        SwingWorker<AnalysisResult, Void> worker = new SwingWorker<AnalysisResult, Void>() {
            @Override
            protected AnalysisResult doInBackground() throws Exception {
                return performAnalysis();
            }

            @Override
            protected void done() {
                try {
                    AnalysisResult result = get();
                    displayResults(result);
                    statusLabel.setText("✅ Analysis complete!");
                    statusLabel.setForeground(SUCCESS_COLOR);
                    progressBar.setString("Complete");
                } catch (Exception e) {
                    resultsArea.setText("❌ Error during analysis: " + e.getMessage());
                    statusLabel.setText("❌ Analysis failed");
                    statusLabel.setForeground(DANGER_COLOR);
                } finally {
                    progressBar.setIndeterminate(false);
                    progressBar.setValue(100);
                    analyzeButton.setEnabled(true);
                }
            }
        };

        worker.execute();
    }

    // Inner class to hold analysis results
    private static class AnalysisResult {
        double pitchVariation, pauseFrequency, speechRate, speechRateScore;
        double energyInstability, stressScore, confidenceScore;
        double totalDuration;
        int pauseCount;
        String stressLevel, confidenceLevel, speechCategory;
        List<String> feedback;
    }

    private AnalysisResult performAnalysis() throws Exception {
        AnalysisResult result = new AnalysisResult();

        // Process audio into frames
        AudioProcessor processor = new AudioProcessor();
        double[][] audioFrames = processor.loadAudioFrames(currentRecording);

        // Initialize analyzers
        PitchAnalyzer pitchAnalyzer = new PitchAnalyzer();
        EnergyAnalyzer energyAnalyzer = new EnergyAnalyzer();
        PauseDetector pauseDetector = new PauseDetector();
        SpeechRateAnalyzer speechRateAnalyzer = new SpeechRateAnalyzer();
        StressScoreCalculator scoreCalculator = new StressScoreCalculator();
        FeedbackGenerator feedbackGenerator = new FeedbackGenerator();

        // Perform analysis
        result.pitchVariation = pitchAnalyzer.analyzePitchVariation(currentRecording);
        result.energyInstability = energyAnalyzer.analyzeEnergyVariation(audioFrames);

        List<Double> pauses = pauseDetector.detectPauses(audioFrames, 16000, 512);
        result.totalDuration = (audioFrames.length * 512) / 16000.0;
        result.pauseFrequency = pauseDetector.calculatePauseFrequency(pauses, result.totalDuration);
        result.pauseCount = pauses.size();

        result.speechRate = speechRateAnalyzer.estimateSpeechRate(audioFrames, 16000, 512);
        result.speechRateScore = speechRateAnalyzer.calculateSpeechRateScore(result.speechRate);
        result.speechCategory = speechRateAnalyzer.getSpeechRateCategory(result.speechRate);

        result.stressScore = scoreCalculator.calculateStressScore(
                result.pitchVariation, result.pauseFrequency, result.speechRateScore, result.energyInstability);

        result.stressLevel = scoreCalculator.getStressLevel(result.stressScore);
        result.confidenceScore = scoreCalculator.getConfidenceScore(result.stressScore);
        result.confidenceLevel = scoreCalculator.getConfidenceLevel(result.confidenceScore);

        result.feedback = feedbackGenerator.generateFeedback(
                result.pitchVariation, result.pauseFrequency, result.speechRate,
                result.energyInstability, result.stressScore);

        return result;
    }

    private void displayResults(AnalysisResult r) {
        // Update results text area
        StringBuilder results = new StringBuilder();
        results.append("═══════════════════════════════════════════════════\n");
        results.append("           VOICE STRESS ANALYSIS REPORT            \n");
        results.append("═══════════════════════════════════════════════════\n\n");

        results.append("📊 VOCAL METRICS:\n");
        results.append(String.format("   • Pitch Variation: %.1f/100 %s\n",
                r.pitchVariation, getMetricEmoji(r.pitchVariation)));
        results.append(String.format("   • Pause Frequency: %.1f/100 %s\n",
                r.pauseFrequency, getMetricEmoji(r.pauseFrequency)));
        results.append(String.format("   • Speech Rate: %.0f WPM (%s) %s\n",
                r.speechRate, r.speechCategory, getSpeechRateEmoji(r.speechRate)));
        results.append(String.format("   • Energy Stability: %.1f/100 %s\n",
                r.energyInstability, getMetricEmoji(r.energyInstability)));
        results.append(String.format("   • Duration: %.1f seconds\n", r.totalDuration));
        results.append(String.format("   • Pauses Detected: %d\n\n", r.pauseCount));

        results.append("🎯 STRESS ASSESSMENT:\n");
        results.append(String.format("   • Stress Score: %.1f/100 (%s) %s\n",
                r.stressScore, r.stressLevel, getStressEmoji(r.stressScore)));
        results.append(String.format("   • Confidence Level: %.1f/100 (%s) %s\n\n",
                r.confidenceScore, r.confidenceLevel, getConfidenceEmoji(r.confidenceScore)));

        results.append("💬 FEEDBACK & RECOMMENDATIONS:\n");
        for (String message : r.feedback) {
            results.append("   " + message + "\n");
        }

        results.append("\n═══════════════════════════════════════════════════\n");
        results.append("                   Analysis Complete!               \n");
        results.append("═══════════════════════════════════════════════════\n");

        resultsArea.setText(results.toString());

        // Update chart
        updateChart(r);
    }

    private void updateChart(AnalysisResult r) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(r.pitchVariation, "Metrics", "Pitch Variation");
        dataset.addValue(r.pauseFrequency, "Metrics", "Pause Frequency");
        dataset.addValue(r.speechRateScore, "Metrics", "Speech Rate Score");
        dataset.addValue(r.energyInstability, "Metrics", "Energy Instability");
        dataset.addValue(r.stressScore, "Overall", "Stress Score");

        JFreeChart chart = ChartFactory.createBarChart(
                "Voice Analysis Metrics",
                "Parameters",
                "Score (0-100)",
                dataset,
                PlotOrientation.VERTICAL,
                true, true, false);

        chart.setBackgroundPaint(PANEL_COLOR);
        chart.getPlot().setBackgroundPaint(new Color(250, 250, 250));

        ChartPanel newChartPanel = new ChartPanel(chart);
        newChartPanel.setPreferredSize(new Dimension(500, 300));

        chartPanel.removeAll();
        chartPanel.add(newChartPanel, BorderLayout.CENTER);
        chartPanel.revalidate();
        chartPanel.repaint();
    }

    private String getMetricEmoji(double score) {
        if (score <= 30)
            return "✅";
        if (score <= 60)
            return "⚠️";
        return "❌";
    }

    private String getStressEmoji(double score) {
        if (score <= 30)
            return "😊";
        if (score <= 60)
            return "😐";
        return "😰";
    }

    private String getConfidenceEmoji(double score) {
        if (score >= 70)
            return "💪";
        if (score >= 40)
            return "👍";
        return "📈";
    }

    private String getSpeechRateEmoji(double wpm) {
        if (wpm >= 120 && wpm <= 150)
            return "✅";
        if (wpm < 100 || wpm > 180)
            return "❌";
        return "⚠️";
    }
}
