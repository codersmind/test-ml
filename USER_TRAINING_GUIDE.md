# User Training Guide - Train the AI Yourself!

## Overview

The ML Guide Assistant now supports **user training** - you can create custom guides for any app action, and the AI will learn from them automatically!

## How to Create a Custom Guide

### Step 1: Open Create Guide Screen
1. Open ML Guide Assistant app
2. Tap **"➕ Create Custom Guide"** button

### Step 2: Enter Guide Information
1. **What do you want to guide?**
   - Enter a description like: "How to make WhatsApp status post"
   - Or: "How to share Instagram story"
   - Or: "How to create Twitter poll"

2. **Current App Detection**
   - The app automatically detects which app you're currently using
   - This helps the AI know when to show your guide

### Step 3: Add Step-by-Step Instructions
1. Enter each step in the text fields:
   - Step 1: "Open WhatsApp app"
   - Step 2: "Tap the Status tab at the top"
   - Step 3: "Tap the + icon"
   - Step 4: "Take a photo or select from gallery"
   - Step 5: "Add text or stickers if desired"
   - Step 6: "Tap Send button"

2. **Add More Steps** if needed:
   - Tap "+ Add More Steps" button
   - Keep adding until your guide is complete

### Step 4: Save & Train
1. Tap **"Save & Train AI"** button
2. Your guide is saved and the AI starts learning from it!

## How the AI Learns

### Automatic Learning Process:
1. **Text Variations**: The AI generates multiple ways to say the same thing
   - "How to make status" → "make status", "create status", "post status"
   
2. **Intent Matching**: When users need help, the AI matches their query to your guide
   - User says: "I want to post WhatsApp status"
   - AI finds your guide: "How to make WhatsApp status post"
   - AI shows your step-by-step guide!

3. **App Context**: The AI knows which app the user is in
   - If user is in WhatsApp and asks about status → Shows your guide
   - If user is in Instagram and asks about status → Shows Instagram guide

## Examples of Custom Guides

### Example 1: WhatsApp Status
**Intent:** "How to make WhatsApp status post"

**Steps:**
1. Open WhatsApp app
2. Tap the "Status" tab at the top
3. Tap the "+" icon or "My Status"
4. Take a photo/video or select from gallery
5. Add text, stickers, or drawings
6. Tap "Send" button
7. Your status will be visible for 24 hours

### Example 2: Instagram Reels
**Intent:** "How to create Instagram Reel"

**Steps:**
1. Open Instagram app
2. Tap the "+" icon at bottom center
3. Select "Reel" from options
4. Record video or select from gallery
5. Add music, effects, or text
6. Tap "Share" to post

### Example 3: Twitter Poll
**Intent:** "How to create Twitter poll"

**Steps:**
1. Open Twitter app
2. Tap the compose button (+)
3. Tap the poll icon (bar chart)
4. Enter your question
5. Add poll options (2-4 options)
6. Set poll duration
7. Tap "Tweet" to publish

## Managing Your Guides

### View All Guides
1. Tap **"📚 My Custom Guides"** in main screen
2. See all guides you've created
3. Tap any guide to view details

### Delete a Guide
1. Open "My Custom Guides"
2. Long-press on a guide
3. Tap "Delete" to remove it

## Tips for Creating Good Guides

### ✅ Do:
- Use clear, simple language
- Number your steps (1, 2, 3...)
- Be specific about button names and locations
- Include what users will see after each step
- Test your guide yourself!

### ❌ Don't:
- Use vague instructions like "do something"
- Skip important steps
- Assume users know where buttons are
- Make steps too long or complex

## How Training Data Works

### Local Storage
- All guides are stored on your device
- Training examples are generated automatically
- No internet required for training

### Cloud Sync (OPTIONAL - FREE)
- **IMPORTANT:** Cloud sync is completely optional
- **The app works 100% offline without cloud sync**
- If you want to share training data (optional), you can use:
  - Free Firebase tier (no credit card needed)
  - Your own free server
  - GitHub API (free)
  - Or skip cloud sync entirely (recommended)
- Your personal data remains private
- No paid services required

## Advanced: API Integration (OPTIONAL - FREE)

**NOTE:** Cloud sync is completely optional. The app works 100% offline.

For developers who want to integrate cloud training (using free services):

```kotlin
// Check if cloud sync is enabled (default: disabled/offline)
val api = TrainingAPI(context)
if (api.isCloudSyncEnabled()) {
    // Upload training data (optional)
    api.uploadTrainingData()
    
    // Download improved model (optional)
    api.downloadImprovedModel()
} else {
    // Offline mode - works perfectly without cloud
}
```

### Free Cloud Options:
1. **Firebase (Free Tier)** - No credit card needed
2. **Your own server** - Use any free hosting
3. **GitHub API** - Free for public repos
4. **Skip cloud sync** - Recommended, works offline

## Troubleshooting

### Guide Not Showing?
- Make sure your intent text matches what users might ask
- Check that the app package matches (WhatsApp, Instagram, etc.)
- Try adding more text variations to your guide

### AI Not Learning?
- The AI learns from patterns across multiple guides
- Create guides for different variations of the same action
- More guides = better learning!

## Privacy

- ✅ All guides stored locally on your device
- ✅ No personal data sent to cloud (unless you opt-in)
- ✅ You control what guides to create
- ✅ You can delete guides anytime

---

**Start training the AI today!** Create your first custom guide and watch the AI learn! 🚀

