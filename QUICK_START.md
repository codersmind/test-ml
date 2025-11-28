# Quick Start Guide

## Step-by-Step Setup

### 1. Install Dependencies

**For Model Training (Python):**
```bash
cd training
pip install -r requirements.txt
```

**For Android Development:**
- Install Android Studio
- Open project and sync Gradle

### 2. Train the Model

```bash
cd training
python train_model.py
```

This creates:
- `output/gemma_2b_mobile.tflite` (~1-2 MB)
- `output/vocab.txt`

### 3. Copy Model to Android Project

```bash
# From training directory
cp output/gemma_2b_mobile.tflite ../app/src/main/assets/
cp output/vocab.txt ../app/src/main/assets/
```

### 4. Build and Install

**Using Android Studio:**
1. Open project
2. Click "Run" or press Shift+F10
3. Select your device/emulator

**Using Command Line:**
```bash
./gradlew installDebug
```

### 5. Enable Permissions

**First Launch:**
1. Open the app
2. Tap "Enable Accessibility Service"
   - Go to Settings → Accessibility
   - Enable "ML Guide Assistant"
3. Tap "Enable Overlay Permission"
   - Go to Settings → Apps → Special app access
   - Enable "Display over other apps" for ML Guide Assistant

### 6. Start Using

1. Tap "Start Guidance" in the app
2. Open Twitter or Facebook
3. The app automatically detects and shows guidance!

## Testing

### Test Twitter Post:
1. Start guidance
2. Open Twitter
3. The overlay will show steps to post a tweet

### Test Facebook Post:
1. Start guidance  
2. Open Facebook
3. The overlay will show steps to create a post

### Manual Test:
- Tap "Guide: Post on Twitter" button
- Tap "Guide: Post on Facebook" button

## Troubleshooting

**Model not found?**
- Check `app/src/main/assets/gemma_2b_mobile.tflite` exists
- App uses rule-based fallback (still works!)

**Accessibility not working?**
- Ensure service is enabled in Settings
- Restart app after enabling

**Overlay not showing?**
- Check overlay permission is granted
- Ensure guidance service is started

## Next Steps

- Add more training data for better accuracy
- Customize guidance steps for your needs
- Add support for more apps (Instagram, WhatsApp, etc.)

