# Testing Checklist - ML Guide Assistant

## Quick Test Guide

### ✅ Pre-Build Checks
- [ ] All Kotlin files compile
- [ ] All XML layouts valid
- [ ] AndroidManifest.xml correct
- [ ] Dependencies resolved

### ✅ Build Verification
- [ ] Project builds successfully
- [ ] No compilation errors
- [ ] APK generated
- [ ] App installs on device

### ✅ Basic Functionality
- [ ] App launches
- [ ] Main screen displays
- [ ] Buttons are clickable
- [ ] Status updates correctly

### ✅ Permissions
- [ ] Accessibility permission can be enabled
- [ ] Overlay permission can be enabled
- [ ] Status shows "Active" when both enabled
- [ ] "Start Guidance" button enables

### ✅ Guidance Service
- [ ] Service starts successfully
- [ ] Notification appears
- [ ] Service runs in background
- [ ] Service stops correctly

### ✅ App Detection
- [ ] Detects Twitter app
- [ ] Detects Facebook app
- [ ] Detects WhatsApp app
- [ ] Detects Instagram app
- [ ] Extracts screen text

### ✅ Guidance Display
- [ ] Overlay appears automatically
- [ ] Steps display correctly
- [ ] Step counter works
- [ ] Next button works
- [ ] Previous button works
- [ ] Close button works

### ✅ Custom Guides
- [ ] Can create guide
- [ ] Guide saves successfully
- [ ] Guide appears in list
- [ ] Can view guide details
- [ ] Can delete guide
- [ ] Custom guide shows in guidance

### ✅ Quick Actions
- [ ] Twitter guide works
- [ ] Facebook guide works
- [ ] WhatsApp guide works
- [ ] Instagram guide works

### ✅ Offline Mode
- [ ] Works without internet
- [ ] All features functional
- [ ] No network errors
- [ ] No crashes

### ✅ Error Handling
- [ ] Handles missing model gracefully
- [ ] Handles permission denials
- [ ] Handles service errors
- [ ] No crashes on errors

---

## Detailed Test Cases

### Test Case 1: App Launch
**Steps:**
1. Install app
2. Launch app
3. Verify main screen appears

**Expected:**
- App opens without crash
- All buttons visible
- Status shows "Inactive" initially

### Test Case 2: Enable Permissions
**Steps:**
1. Tap "Enable Accessibility Service"
2. Enable in Settings
3. Return to app
4. Tap "Enable Overlay Permission"
5. Enable in Settings
6. Return to app

**Expected:**
- Status changes to "Active"
- "Start Guidance" button enabled

### Test Case 3: Start Guidance
**Steps:**
1. Tap "Start Guidance"
2. Check notification
3. Open Twitter app

**Expected:**
- Notification appears
- Overlay shows when Twitter opens
- Guidance steps displayed

### Test Case 4: Create Custom Guide
**Steps:**
1. Tap "Create Custom Guide"
2. Enter: "How to make WhatsApp status"
3. Add 5 steps
4. Tap "Save & Train AI"

**Expected:**
- Guide saves successfully
- Toast message appears
- Returns to main screen

### Test Case 5: View Custom Guides
**Steps:**
1. Tap "My Custom Guides"
2. Verify guide appears
3. Tap guide to view details
4. Long-press to delete

**Expected:**
- Guide listed correctly
- Details show all steps
- Delete works

### Test Case 6: Custom Guide Usage
**Steps:**
1. Create WhatsApp guide
2. Start guidance service
3. Open WhatsApp
4. Verify custom guide shows

**Expected:**
- Custom guide steps appear
- Steps are correct
- Overlay displays properly

---

## Performance Tests

### Memory Test
- Monitor with Android Studio Profiler
- Should stay under 100 MB
- No memory leaks

### Battery Test
- Monitor battery usage
- Should be minimal
- Only active when guidance running

### Speed Test
- App detection: < 100ms
- Intent classification: < 50ms
- Overlay display: < 200ms

---

## Device Compatibility

Test on:
- Android 7.0 (API 24) ✅
- Android 8.0 (API 26) ✅
- Android 10 (API 29) ✅
- Android 12 (API 31) ✅
- Android 14 (API 34) ✅

---

## Known Limitations

1. **Model File:** If `gemma_2b_mobile.tflite` not in assets, uses rule-based fallback (still works)
2. **Accessibility:** Requires user to manually enable in Settings
3. **Overlay:** Requires special permission
4. **App Detection:** Only works for apps with accessibility enabled

---

## Success Criteria

✅ App builds without errors  
✅ App installs successfully  
✅ All core features work  
✅ Custom guides functional  
✅ Offline mode works  
✅ No crashes  
✅ Performance acceptable  

**If all checked, app is ready for use!** 🎉

