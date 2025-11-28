# Complete Setup Steps for ML Guide Assistant

## Overview
This guide will walk you through setting up the complete ML Guide Assistant Android app with offline ML model training.

## Prerequisites Checklist

- [ ] Android Studio (latest version)
- [ ] Android SDK (API 24 or higher)
- [ ] Python 3.8+ installed
- [ ] pip package manager
- [ ] Android device or emulator (API 24+)

## Step 1: Project Setup

### 1.1 Clone/Download Project
```bash
# If using git
git clone <repository-url>
cd ml

# Or extract the project folder
```

### 1.2 Verify Project Structure
Ensure you have:
```
ml/
├── app/
├── training/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Step 2: Train the ML Model

### 2.1 Install Python Dependencies
```bash
cd training
pip install -r requirements.txt
```

**Expected output:**
```
Successfully installed tensorflow-2.14.0 numpy-1.24.3 ...
```

### 2.2 Run Training Script
```bash
python train_model.py
```

**What happens:**
1. Creates training dataset (Twitter/Facebook guidance intents)
2. Builds neural network model
3. Trains model (50 epochs)
4. Converts to TensorFlow Lite format
5. Quantizes to INT8 (reduces size to ~1-2 MB)
6. Saves model and vocabulary

**Expected output:**
```
Preparing training data...
Training data shape: (50, 128)
Labels shape: (50,)
Creating model...
Training model...
Epoch 1/50
...
Model saved to output/gemma_2b_mobile.tflite
Model size: 1.23 MB
Vocabulary saved to output/vocab.txt
Training complete!
```

### 2.3 Verify Output Files
Check that these files exist:
```bash
ls -lh training/output/
# Should show:
# - gemma_2b_mobile.tflite (~1-2 MB)
# - vocab.txt
# - vocab.json
```

## Step 3: Copy Model to Android Project

### 3.1 Create Assets Directory (if needed)
```bash
mkdir -p app/src/main/assets
```

### 3.2 Copy Model Files
```bash
# From training directory
cp output/gemma_2b_mobile.tflite ../app/src/main/assets/
cp output/vocab.txt ../app/src/main/assets/
```

**Verify:**
```bash
ls app/src/main/assets/
# Should show:
# - gemma_2b_mobile.tflite
# - vocab.txt
# - README.txt
```

## Step 4: Build Android App

### 4.1 Open in Android Studio
1. Launch Android Studio
2. File → Open → Select `ml` folder
3. Wait for Gradle sync to complete

### 4.2 Sync Gradle
- Click "Sync Now" if prompted
- Or: File → Sync Project with Gradle Files

### 4.3 Build Project
**Option A: Android Studio**
- Build → Make Project (Ctrl+F9 / Cmd+F9)

**Option B: Command Line**
```bash
./gradlew build
```

**Expected:** Build successful

## Step 5: Install on Device

### 5.1 Enable Developer Options
On your Android device:
1. Settings → About Phone
2. Tap "Build Number" 7 times
3. Developer options enabled

### 5.2 Enable USB Debugging
1. Settings → Developer Options
2. Enable "USB Debugging"

### 5.3 Connect Device
- Connect via USB
- Accept "Allow USB debugging" prompt on device

### 5.4 Install App
**Option A: Android Studio**
- Click Run button (green play icon)
- Select your device
- Click OK

**Option B: Command Line**
```bash
./gradlew installDebug
```

## Step 6: Configure Permissions

### 6.1 First Launch
Open "ML Guide Assistant" app on your device

### 6.2 Enable Accessibility Service
1. In app, tap "Enable Accessibility Service"
2. Settings → Accessibility opens
3. Find "ML Guide Assistant"
4. Toggle ON
5. Confirm "Allow" if prompted
6. Return to app

### 6.3 Enable Overlay Permission
1. In app, tap "Enable Overlay Permission"
2. Settings → Special app access opens
3. Tap "Display over other apps"
4. Find "ML Guide Assistant"
5. Toggle ON
6. Return to app

### 6.4 Verify Status
- App should show "Status: Active"
- "Start Guidance" button should be enabled

## Step 7: Test the App

### 7.1 Start Guidance Service
1. Tap "Start Guidance" button
2. Notification appears: "Guidance service is running"

### 7.2 Test Twitter Guidance
1. Open Twitter (X) app
2. Overlay should appear automatically
3. Shows steps for current screen context
4. Use Next/Previous to navigate steps

### 7.3 Test Facebook Guidance
1. Open Facebook app
2. Overlay appears with guidance
3. Follow step-by-step instructions

### 7.4 Manual Test
1. In ML Guide Assistant app
2. Tap "Guide: Post on Twitter"
3. Overlay shows Twitter posting steps
4. Tap "Guide: Post on Facebook"
5. Overlay shows Facebook posting steps

## Step 8: Verify ML Model

### 8.1 Check Model Loading
1. Open Android Studio
2. View → Tool Windows → Logcat
3. Filter: "MobileGemmaModel"
4. Should see: "Model loaded successfully" or "Using fallback"

### 8.2 Test Intent Classification
The model should correctly classify:
- "post on twitter" → POST_TWITTER
- "like facebook post" → LIKE_FACEBOOK
- "chat on twitter" → CHAT_TWITTER

## Troubleshooting

### Model Not Found
**Problem:** App uses rule-based fallback
**Solution:**
1. Verify `app/src/main/assets/gemma_2b_mobile.tflite` exists
2. Check file size (~1-2 MB)
3. Rebuild app: `./gradlew clean build`

### Accessibility Not Working
**Problem:** App doesn't detect other apps
**Solution:**
1. Settings → Accessibility → Verify service enabled
2. Restart ML Guide Assistant app
3. Check for conflicting accessibility services

### Overlay Not Showing
**Problem:** Guidance overlay doesn't appear
**Solution:**
1. Verify overlay permission granted
2. Check notification - service must be running
3. Try manual test buttons first

### Build Errors
**Problem:** Gradle build fails
**Solution:**
1. File → Invalidate Caches → Restart
2. Sync Gradle again
3. Check Android SDK installed
4. Verify Kotlin version compatibility

### Training Errors
**Problem:** Python training fails
**Solution:**
1. Verify TensorFlow installed: `pip show tensorflow`
2. Check Python version: `python --version` (need 3.8+)
3. Try: `pip install --upgrade tensorflow`

## Next Steps

### Improve Model
1. Add more training data to `training/train_model.py`
2. Increase epochs for better accuracy
3. Add data augmentation

### Add More Apps
1. Add package name to `MobileGemmaModel.kt`
2. Add training examples
3. Add guidance steps

### Customize UI
1. Edit `app/src/main/res/layout/guidance_overlay.xml`
2. Modify colors in `values/colors.xml`
3. Adjust overlay position in `GuidanceOverlayService.kt`

## Support

If you encounter issues:
1. Check Logcat for error messages
2. Verify all permissions granted
3. Ensure model files in correct location
4. Try clean rebuild: `./gradlew clean build installDebug`

---

**Congratulations!** Your ML Guide Assistant is ready to use! 🎉

