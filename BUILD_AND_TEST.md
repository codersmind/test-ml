# Build and Test Guide

## Prerequisites

1. **Android Studio** (Recommended) - Download from [developer.android.com](https://developer.android.com/studio)
2. **Android SDK** - API 24+ (Android 7.0+)
3. **JDK 8+** - Java Development Kit

## Option 1: Build with Android Studio (Recommended)

### Step 1: Open Project
1. Launch Android Studio
2. Click **File → Open**
3. Select the `ml` folder (project root)
4. Wait for Gradle sync to complete

### Step 2: Sync Gradle
- Android Studio will automatically sync
- Or click **File → Sync Project with Gradle Files**
- Wait for dependencies to download

### Step 3: Build Project
**Method A: Menu**
- Click **Build → Make Project** (Ctrl+F9 / Cmd+F9)

**Method B: Terminal in Android Studio**
```bash
./gradlew build
```

### Step 4: Check Build Status
- Look at **Build** tab at bottom
- Should show: **BUILD SUCCESSFUL**
- If errors, check error messages

### Step 5: Install on Device/Emulator
1. Connect Android device via USB (or start emulator)
2. Enable **USB Debugging** on device
3. Click **Run** button (green play icon) or press **Shift+F10**
4. Select your device/emulator
5. Click **OK**

---

## Option 2: Build with Command Line

### Step 1: Install Gradle
Download from [gradle.org](https://gradle.org/install/) or use Android Studio's Gradle

### Step 2: Create Gradle Wrapper
```bash
gradle wrapper --gradle-version 8.2
```

### Step 3: Build
```bash
# Windows
gradlew.bat build

# Linux/Mac
./gradlew build
```

### Step 4: Install
```bash
# Windows
gradlew.bat installDebug

# Linux/Mac
./gradlew installDebug
```

---

## Testing the App

### Test 1: Basic Functionality

1. **Open App**
   - Launch "ML Guide Assistant"
   - Should see main screen with buttons

2. **Check Permissions**
   - Tap "Enable Accessibility Service"
   - Go to Settings → Accessibility
   - Enable "ML Guide Assistant"
   - Return to app

3. **Enable Overlay**
   - Tap "Enable Overlay Permission"
   - Go to Settings → Special app access
   - Enable "Display over other apps" for ML Guide Assistant
   - Return to app

4. **Verify Status**
   - Should show "Status: Active"
   - "Start Guidance" button should be enabled

### Test 2: Guidance Service

1. **Start Service**
   - Tap "Start Guidance"
   - Notification should appear: "Guidance service is running"

2. **Open Twitter**
   - Open Twitter (X) app
   - Overlay should appear automatically
   - Shows guidance steps

3. **Navigate Steps**
   - Tap "Next" to see next step
   - Tap "Previous" to go back
   - Tap "Close" to dismiss

### Test 3: Custom Guides

1. **Create Guide**
   - Tap "➕ Create Custom Guide"
   - Enter: "How to make WhatsApp status post"
   - Add steps:
     - "Open WhatsApp"
     - "Tap Status tab"
     - "Tap + icon"
     - "Take photo"
     - "Tap Send"
   - Tap "Save & Train AI"

2. **View Guides**
   - Tap "📚 My Custom Guides"
   - Should see your guide listed
   - Tap guide to view details

3. **Test Custom Guide**
   - Open WhatsApp
   - Guidance should show your custom steps
   - Verify steps are correct

### Test 4: Quick Actions

1. **Twitter Guide**
   - Tap "Guide: Post on Twitter"
   - Overlay shows Twitter posting steps

2. **Facebook Guide**
   - Tap "Guide: Post on Facebook"
   - Overlay shows Facebook posting steps

3. **WhatsApp Guide**
   - Tap "Guide: Send WhatsApp Message"
   - Overlay shows WhatsApp messaging steps

4. **Instagram Guide**
   - Tap "Guide: Post on Instagram"
   - Overlay shows Instagram posting steps

### Test 5: Offline Mode

1. **Turn Off Internet**
   - Disable WiFi
   - Disable Mobile Data

2. **Test Features**
   - All features should work
   - Create custom guides ✅
   - View guides ✅
   - Get guidance ✅
   - Everything works offline ✅

### Test 6: Error Handling

1. **Model Missing**
   - App should use rule-based fallback
   - Still shows guidance
   - No crashes

2. **Service Errors**
   - If overlay permission denied → Shows error message
   - If accessibility disabled → Shows status inactive
   - Graceful error handling

---

## Build Verification Checklist

### ✅ Code Quality
- [ ] No compilation errors
- [ ] No linter warnings
- [ ] All imports resolved
- [ ] All resources found

### ✅ Functionality
- [ ] App launches successfully
- [ ] Permissions can be enabled
- [ ] Guidance service starts
- [ ] Overlay displays correctly
- [ ] Custom guides can be created
- [ ] Guides can be viewed/deleted

### ✅ ML Model
- [ ] Model loads (if present)
- [ ] Rule-based fallback works
- [ ] Intent classification works
- [ ] Custom guides are matched

### ✅ Offline Mode
- [ ] Works without internet
- [ ] All features functional
- [ ] No network errors

---

## Common Build Issues

### Issue 1: Gradle Sync Failed
**Solution:**
- Check internet connection
- File → Invalidate Caches → Restart
- Sync Gradle again

### Issue 2: SDK Not Found
**Solution:**
- Tools → SDK Manager
- Install Android SDK Platform 34
- Install Build Tools

### Issue 3: Kotlin Version Mismatch
**Solution:**
- Update Kotlin plugin in Android Studio
- Or update `build.gradle.kts` Kotlin version

### Issue 4: Dependency Download Failed
**Solution:**
- Check internet connection
- Try: File → Invalidate Caches → Restart
- Or manually download dependencies

### Issue 5: Build Errors
**Solution:**
- Check error messages in Build tab
- Fix missing imports
- Fix resource references
- Clean project: Build → Clean Project

---

## Testing Checklist

### Pre-Release Testing

- [ ] App installs successfully
- [ ] All permissions work
- [ ] Guidance service runs
- [ ] Overlay displays correctly
- [ ] Custom guides save/load
- [ ] ML model works (if included)
- [ ] Rule-based fallback works
- [ ] Offline mode works
- [ ] No crashes
- [ ] No memory leaks
- [ ] Battery usage acceptable

### Device Testing

Test on:
- [ ] Android 7.0 (API 24)
- [ ] Android 8.0 (API 26)
- [ ] Android 10 (API 29)
- [ ] Android 12 (API 31)
- [ ] Android 14 (API 34)

### App Testing

Test with:
- [ ] Twitter app
- [ ] Facebook app
- [ ] WhatsApp app
- [ ] Instagram app
- [ ] Other apps (should show unknown)

---

## Performance Testing

### Memory Usage
- Monitor with Android Studio Profiler
- Should be < 100 MB
- No memory leaks

### Battery Impact
- Monitor battery usage
- Should be minimal
- Only active when guidance running

### Response Time
- App detection: < 100ms
- Intent classification: < 50ms
- Overlay display: < 200ms

---

## Debugging

### Enable Logging
```kotlin
// Check Logcat in Android Studio
// Filter by: "MLGuideApp", "MobileGemmaModel", "AppDetectionService"
```

### Common Log Tags
- `MobileGemmaModel` - ML model operations
- `AppDetectionService` - App detection
- `GuidanceOverlayService` - Overlay service
- `UserTrainingData` - Training data
- `ModelTrainer` - Model training

### Debug Steps
1. Open Android Studio
2. Connect device/start emulator
3. Run app in debug mode
4. Check Logcat for errors
5. Use breakpoints if needed

---

## Release Build

### Step 1: Generate Signed APK
1. Build → Generate Signed Bundle / APK
2. Create keystore (if first time)
3. Select release build type
4. Generate APK

### Step 2: Test Release APK
- Install on device
- Test all features
- Verify performance

### Step 3: ProGuard (Optional)
- Enable in `build.gradle.kts`
- Test thoroughly
- Check for crashes

---

## Summary

✅ **Build:** Use Android Studio (easiest) or command line  
✅ **Test:** Follow test checklist above  
✅ **Debug:** Use Logcat and breakpoints  
✅ **Release:** Generate signed APK  

The app is ready to build and test! 🚀

