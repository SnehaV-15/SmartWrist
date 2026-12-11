# SmartWrist – Wearable Health Monitoring and Diabetes Risk Screening System

<p align="center">
  <strong>A Privacy-Focused Wearable Health Monitoring Application</strong>
</p>

## 📌 Project Overview

**SmartWrist** is a wearable health monitoring and preliminary diabetes risk screening system that combines embedded hardware, Bluetooth communication, and an Android application.

The system uses a PPG Pulse Sensor to monitor heart rate and an LM35 temperature sensor to measure skin temperature. An Arduino Uno processes the sensor readings and transmits the data to an Android application through Bluetooth Classic communication.

The Android application provides a user-friendly dashboard for monitoring physiological readings and performing preliminary Type 2 Diabetes Risk Screening based on the **American Diabetes Association (ADA) Type 2 Diabetes Risk Test**.

The application follows a privacy-focused approach by keeping live physiological readings in memory rather than persistently storing them in a database.

## 🎯 Objectives

- Develop an affordable wearable health monitoring prototype.
- Monitor heart rate and skin temperature in real time.
- Establish wireless communication between wearable hardware and an Android application.
- Provide preliminary Type 2 Diabetes risk screening using ADA-based rules.
- Maintain user privacy through local data handling.

## ✨ Key Features

### 1. User Onboarding and Profile Management
- User onboarding and profile creation.
- Persistent storage of user profile information.
- Local profile management using Room Database.

### 2. Heart Rate Monitoring
- Collects heart rate readings using a PPG Pulse Sensor.
- Receives sensor data through Bluetooth communication.
- Displays physiological readings in the Android application.

### 3. Temperature Monitoring
- Uses an LM35 temperature sensor.
- Receives temperature readings from the Arduino-based wearable prototype.
- Displays temperature information on the application dashboard.

### 4. Diabetes Risk Screening
- Implements an ADA Type 2 Diabetes Risk Test-based assessment.
- Uses rule-based scoring to calculate a preliminary risk score.
- Applies a score threshold of 5 points for risk categorization.
- Provides an initial risk screening result.

### 5. Privacy-Focused Data Management
- Stores user profile information locally using Room Database.
- Keeps live heart rate and temperature readings in memory.
- Uses Kotlin StateFlow and in-memory data structures for live readings.
- Implements a 30-second rolling average for physiological monitoring.

## 🛠️ Technology Stack

| Category | Technologies |
|---|---|
| Mobile Development | Android Studio |
| Programming Language | Kotlin |
| UI Framework | Jetpack Compose |
| Database | Room Database (SQLite) |
| Bluetooth Communication | Bluetooth Classic |
| Hardware Controller | Arduino Uno |
| Heart Rate Sensor | PPG Pulse Sensor |
| Temperature Sensor | LM35 |
| Wireless Module | HC-05 Bluetooth Module |
| Asynchronous Programming | Kotlin Coroutines and Flow |
| Architecture | ViewModel-based architecture |

## 🔌 Hardware Components

| Component | Purpose |
|---|---|
| Arduino Uno | Processes sensor readings |
| PPG Pulse Sensor | Measures heart rate |
| LM35 | Measures skin temperature |
| HC-05 Bluetooth Module | Transmits readings wirelessly |
| 16×2 LCD Display | Displays sensor information |

## 🏗️ System Architecture

The SmartWrist system consists of three major layers:

**1. Hardware Layer**
- PPG Pulse Sensor collects heart rate readings.
- LM35 collects temperature readings.
- Arduino Uno processes the sensor information.
- HC-05 enables Bluetooth communication.

**2. Communication Layer**
- Bluetooth Classic establishes communication between the Arduino-based device and the Android application.
- Sensor readings are transmitted wirelessly to the application.

**3. Android Application Layer**
- Kotlin and Jetpack Compose provide the user interface.
- Bluetooth Connection Manager handles device communication.
- ViewModel manages application state.
- Kotlin StateFlow manages live physiological readings.
- Room Database stores user profile information.

## 🔄 Data Flow

```text
PPG Pulse Sensor       LM35
       |                 |
       |                 |
       +--------+--------+
                |
           Arduino Uno
                |
          HC-05 Bluetooth
                |
          Bluetooth Classic
                |
         Android Application
                |
       Bluetooth Connection
             Manager
                |
          ViewModel
                |
       Kotlin StateFlow
                |
        Live Dashboard
                |
       30-Second Rolling
            Average
```

**User Profile Storage:**

```text
User Profile
     |
Room Database
     |
UserProfileDao
     |
Local SQLite Storage
```

## 🗂️ Project Structure

```text
SmartWrist/
│
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/smartwristdemo/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── AppDatabase.kt
│   │   │   │   ├── BluetoothConnectionManager.kt
│   │   │   │   ├── BluetoothViewModel.kt
│   │   │   │   ├── DiabetesRiskCalculator.kt
│   │   │   │   ├── UserProfile.kt
│   │   │   │   ├── UserProfileDao.kt
│   │   │   │   │
│   │   │   │   └── ui/theme/
│   │   │   │       ├── Color.kt
│   │   │   │       ├── Theme.kt
│   │   │   │       └── Type.kt
│   │   │   │
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   │
│   │   ├── androidTest/
│   │   └── test/
│   │
│   └── build.gradle.kts
│
├── gradle/
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
├── gradlew
└── README.md
```

## 🚀 Getting Started

### Prerequisites

Before running the application, make sure you have:

- Android Studio installed.
- Kotlin and Android development support.
- An Android device or compatible emulator.
- Arduino Uno and the required hardware components for live sensor monitoring.
- HC-05 Bluetooth module for hardware communication.

### Installation

**Step 1: Clone the repository**

```bash
git clone https://github.com/SnehaV-15/SmartWrist.git
```

**Step 2: Open the project**

- Launch Android Studio.
- Select Open.
- Navigate to the cloned SmartWrist folder.
- Open the project.

**Step 3: Sync Gradle**

Allow Android Studio to sync the Gradle dependencies.

**Step 4: Run the application**

- Connect an Android device or start an emulator.
- Build and run the application.

**Step 5: Connect the wearable device**

For live hardware monitoring:

- Power on the Arduino-based wearable prototype.
- Pair the Android device with the HC-05 Bluetooth module through the appropriate Android Bluetooth settings.
- Open the application and establish the Bluetooth connection.

## 🔒 Privacy and Data Handling

SmartWrist follows a local-first data handling approach.

- User profile information is stored locally using Room Database.
- Heart rate and temperature readings are maintained in memory.
- Live readings are not persistently stored in the database.
- Kotlin StateFlow supports reactive updates to the application interface.

## ⚠️ Important Disclaimer

SmartWrist is an academic prototype developed for wearable health monitoring and preliminary risk screening.

- The diabetes screening feature is based on the ADA Type 2 Diabetes Risk Test.
- The screening result is not a medical diagnosis.
- Heart rate and skin temperature readings are intended for prototype monitoring and should not be treated as clinically validated measurements.
- The application is not a replacement for professional medical advice, testing, or diagnosis.

## 🔮 Future Enhancements

- Improve sensor accuracy and hardware calibration.
- Enhance Bluetooth connectivity and reliability.
- Introduce historical health data visualization with appropriate privacy controls.
- Improve the monitoring dashboard.
- Extend device compatibility and testing.

## 👩‍💻 Project Information

**Project Name:** SmartWrist

**Domain:** Wearable Technology | Android Application Development | Health Monitoring

**Repository:** [SmartWrist on GitHub](https://github.com/SnehaV-15/SmartWrist)

**Development Tools:** Android Studio, Arduino IDE

---

⭐ If you find this project interesting, consider starring the repository!

**Note:** This project was developed for academic and educational purposes.
