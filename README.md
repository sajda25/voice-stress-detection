<div align="center">

# 🎙️ Voice Stress Detection System

### AI-Powered Interview Practice Coach

[![Java](https://img.shields.io/badge/Java-11+-orange.svg)](https://www.oracle.com/java/)
[![Maven](https://img.shields.io/badge/Maven-3.6+-blue.svg)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Build](https://img.shields.io/badge/Build-Passing-brightgreen.svg)]()

**Analyze your voice patterns • Get instant feedback • Ace your interviews**

</div>

---

## 📋 Overview

Voice Stress Detection System is an intelligent desktop application that analyzes vocal stress patterns during interview practice sessions. Using advanced signal processing algorithms, it provides real-time feedback on pitch variation, speech rate, pauses, and energy levels to help candidates improve their interview performance.

### Application Interface

![Application Interface](screenshots/main-interface.png)
_Professional UI with recording controls and real-time visualization_

### Analysis Results with Visualization

![Analysis Results](screenshots/analysis-results.png)
_Detailed stress metrics with interactive bar chart showing all voice parameters_

---

## ✨ Features

### 🎤 Voice Recording

- High-quality audio capture (16kHz, 16-bit)
- Real-time recording timer
- Simple one-click record/stop controls
- Automatic file management

### 📊 Advanced Analysis

| Feature             | Description                                        | Algorithm                            |
| ------------------- | -------------------------------------------------- | ------------------------------------ |
| **Pitch Variation** | Detects voice pitch changes indicating nervousness | Custom Autocorrelation               |
| **Pause Detection** | Identifies hesitations and uncomfortable silences  | Energy-based thresholding            |
| **Speech Rate**     | Measures words per minute (WPM)                    | Peak detection + syllable estimation |
| **Energy Analysis** | Analyzes voice volume stability                    | RMS calculation                      |
| **Stress Score**    | Comprehensive 0-100 assessment                     | Weighted algorithm                   |

### 🎯 Smart Feedback

- Personalized recommendations based on your metrics
- Color-coded visual indicators (✅ ⚠️ ❌)
- Actionable tips for improvement
- Confidence level assessment

### 📈 Visualization

- Real-time bar chart using JFreeChart
- Professional color-coded metrics
- Easy-to-read result summaries
- Progress tracking

---

## 🚀 Installation

### Prerequisites

- ☕ **Java 11 or higher** ([Download](https://adoptium.net/))
- 🔧 **Maven 3.6+** ([Download](https://maven.apache.org/download.cgi))
- 🎤 **Microphone** (built-in or external)

### Quick Start

```bash
# Clone the repository
git clone https://github.com/yourusername/voice-stress-detection.git
cd voice-stress-detection

# Build the project
mvn clean package assembly:single

# Run the application
java -jar target/voice-stress-detection-1.0.0-jar-with-dependencies.jar
```

### Alternative: Run Script

```bash
# Windows
build.bat
run.bat

# Linux/Mac
chmod +x build.sh run.sh
./build.sh
./run.sh
```

---

## 📖 Usage

### Step-by-Step Guide

1. **Launch Application**

   ```bash
   java -jar target/voice-stress-detection-1.0.0-jar-with-dependencies.jar
   ```

2. **Start Recording** 🔴
   - Click the "Start Recording" button
   - Timer will display recording duration
   - Speak clearly for 10-30 seconds

3. **Stop Recording** ⏹
   - Click "Stop Recording" when finished
   - Audio is automatically saved

4. **Analyze Voice** 📊
   - Click "Analyze Voice" button
   - Wait for processing (typically 2-5 seconds)
   - Review your results

5. **Interpret Results** 📈
   - **Stress Score**: 0-30 (Low) • 31-60 (Moderate) • 61-100 (High)
   - **Confidence Score**: Higher is better
   - **Speech Rate**: Optimal range is 120-150 WPM
   - **Review Feedback**: Follow personalized recommendations

---

## 🧮 Stress Score Algorithm

The application uses a scientifically-weighted formula to calculate your stress level:

```
Stress Score = (0.30 × Pitch Variation) +
               (0.25 × Pause Frequency) +
               (0.25 × Speech Rate Score) +
               (0.20 × Energy Instability)
```

### Metrics Breakdown

- **Pitch Variation (30%)**: Higher variation indicates nervousness
- **Pause Frequency (25%)**: Excessive pauses suggest uncertainty
- **Speech Rate (25%)**: Too fast or slow indicates stress
- **Energy Instability (20%)**: Inconsistent volume shows lack of control

---

## 🛠️ Technology Stack

<div align="center">

| Technology                 | Purpose          | Version |
| -------------------------- | ---------------- | ------- |
| ☕ **Java**                | Core Language    | 11+     |
| 🔨 **Maven**               | Build Management | 3.6+    |
| 🎵 **Java Sound API**      | Audio Recording  | Native  |
| 📊 **JFreeChart**          | Visualization    | 1.5.3   |
| 🧮 **Apache Commons Math** | Statistics       | 3.6.1   |
| 🖼️ **Swing**               | GUI Framework    | Native  |

</div>

### Key Algorithms Implemented

- **Autocorrelation** for pitch detection
- **RMS (Root Mean Square)** for energy analysis
- **Peak Detection** for speech rate estimation
- **Statistical Analysis** for variation metrics

---

## 📁 Project Structure

```
voice-stress-detection/
├── 📂 src/main/java/com/interview/stress/
│   ├── 🎯 VoiceStressDetectionApp.java    # Main entry point
│   ├── 📂 audio/
│   │   └── AudioRecorder.java              # Recording functionality
│   ├── 📂 analysis/
│   │   ├── PitchAnalyzer.java             # Pitch detection (Autocorrelation)
│   │   ├── EnergyAnalyzer.java            # Energy/volume analysis
│   │   ├── PauseDetector.java             # Silence detection
│   │   ├── SpeechRateAnalyzer.java        # WPM calculation
│   │   └── StressScoreCalculator.java     # Scoring algorithm
│   ├── 📂 feedback/
│   │   └── FeedbackGenerator.java         # Personalized feedback
│   ├── 📂 ui/
│   │   └── MainFrame.java                 # GUI interface
│   └── 📂 util/
│       └── AudioProcessor.java            # Audio utilities
├── 📂 screenshots/                         # Application screenshots
├── 📂 recordings/                          # Saved voice recordings
├── 📄 pom.xml                             # Maven configuration
├── 📄 README.md                           # This file
└── 📄 LICENSE                             # MIT License
```

---

## 🎓 How It Works

### 1. Audio Capture

- Records audio at 16kHz sample rate
- Uses Java Sound API's `TargetDataLine`
- Saves as WAV format for processing

### 2. Signal Processing

- **Frame Extraction**: Splits audio into 512-sample frames
- **Windowing**: Applies Hamming window to reduce spectral leakage
- **Feature Extraction**: Calculates pitch, energy, and temporal features

### 3. Analysis Pipeline

```
Audio Input → Frame Extraction → Feature Calculation → Scoring → Feedback Generation
```

### 4. Visualization

- Displays metrics on interactive bar chart
- Color-coded results for quick interpretation
- Detailed text report with recommendations

---

## 🤝 Contributing

Contributions are welcome!

---

## 👨‍💻 Author

**Sajda Sabnam**

## 🙏 Acknowledgments

- 🎵 Java Sound API for audio processing capabilities
- 📊 JFreeChart for visualization library
- 🧮 Apache Commons Math for statistical functions
- 💡 Inspired by the need for better interview preparation tools

---

<div align="center">

**Built with ❤️ **

[⬆ Back to Top](#-voice-stress-detection-system)

</div>
