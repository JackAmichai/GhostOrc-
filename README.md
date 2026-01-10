# Ghost Orchestrator

Ghost Orchestrator is an Android automation tool that uses Accessibility Services to interact with other applications (specifically ChatGPT).

## Features
- **Ghost Automation Service**: An Accessibility Service that can scan screen content and perform actions (click, type).
- **Floating Button Overlay**: A floating button to trigger automation scripts.
- **Node Scanner**: Heuristic-based scanner to find UI elements (inputs, buttons) in third-party apps.

## Prerequisites
- Android SDK (API Level 34)
- JDK 17+

## Setup
1. Clone the repository.
2. Open in Android Studio.
3. Build and Run on a device/emulator (Android 8.0+ recommended).

## Permissions
The app requires:
- **Accessibility Service**: To read screen content and perform gestures.
- **System Alert Window (Overlay)**: To show the floating trigger button.

## Usage
1. Launch the app.
2. Click "Enable Accessibility" and turn on "Ghost Orchestrator" service.
3. Click "Enable Overlay" and grant the permission.
4. Click "Start Overlay" to show the ghost button.
5. Open target app (e.g., ChatGPT) and click the ghost button to run the test script.

## Development
- **Main Logic**: `GhostTestExecutor.kt` contains the automation script.
- **Heuristics**: `NodeScanner.kt` contains the logic to find nodes by text/hints.
