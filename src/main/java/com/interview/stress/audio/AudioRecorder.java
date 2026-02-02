package com.interview.stress.audio;

import javax.sound.sampled.*;
import java.io.*;

/**
 * Handles audio recording from microphone
 * Saves recordings as WAV files
 */
public class AudioRecorder {

    private static final int SAMPLE_RATE = 16000; // 16 kHz (good for voice)
    private static final int SAMPLE_SIZE_BITS = 16; // 16-bit audio
    private static final int CHANNELS = 1; // Mono
    private static final boolean SIGNED = true;
    private static final boolean BIG_ENDIAN = false;

    private TargetDataLine targetLine;
    private AudioFormat audioFormat;
    private boolean isRecording = false;
    private File outputFile;

    public AudioRecorder() {
        audioFormat = new AudioFormat(
                SAMPLE_RATE,
                SAMPLE_SIZE_BITS,
                CHANNELS,
                SIGNED,
                BIG_ENDIAN);
    }

    /**
     * Start recording audio
     * 
     * @param outputFilePath Path where WAV file will be saved
     * @throws LineUnavailableException if microphone is not available
     */
    public void startRecording(String outputFilePath) throws LineUnavailableException {
        outputFile = new File(outputFilePath);

        DataLine.Info info = new DataLine.Info(TargetDataLine.class, audioFormat);

        if (!AudioSystem.isLineSupported(info)) {
            throw new LineUnavailableException("Microphone not supported");
        }

        targetLine = (TargetDataLine) AudioSystem.getLine(info);
        targetLine.open(audioFormat);
        targetLine.start();

        isRecording = true;

        // Start recording in separate thread
        Thread recordingThread = new Thread(() -> {
            AudioInputStream audioStream = new AudioInputStream(targetLine);
            try {
                AudioSystem.write(audioStream, AudioFileFormat.Type.WAVE, outputFile);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        recordingThread.start();
    }

    /**
     * Stop recording and save file
     */
    public void stopRecording() {
        if (isRecording && targetLine != null) {
            targetLine.stop();
            targetLine.close();
            isRecording = false;
        }
    }

    /**
     * Check if currently recording
     */
    public boolean isRecording() {
        return isRecording;
    }

    /**
     * Get the audio format being used
     */
    public AudioFormat getAudioFormat() {
        return audioFormat;
    }

    /**
     * Get the output file path
     */
    public File getOutputFile() {
        return outputFile;
    }
}
