# Google Play Store Deployment Guide - Nokia Snake

## Prerequisites

1. **Google Play Developer Account** - $25 one-time registration fee
   - Sign up at: https://play.google.com/console/signup

2. **Signed Release APK or AAB** (Android App Bundle recommended)

3. **All required assets** (see checklist below)

---

## Step 1: Build a Signed Release

### Generate a Signing Key (one-time)
```bash
keytool -genkey -v -keystore nokia-snake-release.keystore -alias nokia-snake -keyalg RSA -keysize 2048 -validity 10000
```

### Configure signing in app/build.gradle.kts
Add to android block:
```kotlin
signingConfigs {
    create("release") {
        storeFile = file("nokia-snake-release.keystore")
        storePassword = "YOUR_STORE_PASSWORD"
        keyAlias = "nokia-snake"
        keyPassword = "YOUR_KEY_PASSWORD"
    }
}
buildTypes {
    release {
        signingConfig = signingConfigs.getByName("release")
        isMinifyEnabled = true
        proguardFiles(
            getDefaultProguardFile("proguard-android-optimize.txt"),
            "proguard-rules.pro"
        )
    }
}
```

### Build Release AAB (recommended)
```bash
./gradlew bundleRelease
```
Output: `app/build/outputs/bundle/release/app-release.aab`

### Or Build Release APK
```bash
./gradlew assembleRelease
```
Output: `app/build/outputs/apk/release/app-release.apk`

---

## Step 2: Prepare Required Assets

### App Icon (512x512 PNG)
1. Open `deploy/icons/app_icon_512x512.svg` in an image editor (Inkscape, Illustrator, Figma)
2. Export as PNG at 512x512 pixels
3. Save as `deploy/icons/app_icon_512x512.png`
4. Maximum file size: 1024 KB

### Feature Graphic (1024x500 PNG)
1. Open `deploy/graphics/feature_graphic_1024x500.svg`
2. Export as PNG at 1024x500 pixels
3. Save as `deploy/graphics/feature_graphic_1024x500.png`
4. Format: JPEG or 24-bit PNG (no transparency)

### Screenshots (minimum 2, recommended 4-8)
**Phone Screenshots:**
- Resolution: 1080x1920 (or 16:9 aspect ratio)
- Minimum: 320px on shortest side
- Maximum: 3840px on longest side
- Format: JPEG or 24-bit PNG (no transparency)
- Max file size: 8MB each

**Capture screenshots by:**
1. Install the debug APK on a device or emulator
2. Play the game to desired states
3. Take screenshots of:
   - Title/start screen
   - Active gameplay (various states)
   - Game over screen with score

**Screenshot best practices:**
- Show actual gameplay UI
- First 3 screenshots are most important
- No misleading content
- No promotional text like "Best Game" or "Download Now"

---

## Step 3: Host Privacy Policy

The privacy policy MUST be hosted on a publicly accessible URL.

**Options:**
1. **GitHub Pages** (free)
   - Create a public repo
   - Upload `privacy_policy.html`
   - Enable GitHub Pages
   - URL: `https://yourusername.github.io/repo/privacy_policy.html`

2. **Your own website**
   - Upload `privacy_policy.html` to your server

3. **Google Sites** (free)
   - Create a site and paste privacy policy content

**Important:**
- URL must be HTTPS
- Must be publicly accessible (no login required)
- Cannot be a PDF
- Update [DATE] and [YOUR_EMAIL_ADDRESS] placeholders

---

## Step 4: Create Play Console Listing

1. Go to https://play.google.com/console
2. Click "Create app"
3. Fill in:
   - App name: "Nokia Snake"
   - Default language: English
   - App or game: Game
   - Free or paid: Your choice
   - Accept declarations

### Store Listing Tab
Copy content from `STORE_LISTING.md`:
- Short description (80 chars max)
- Full description (4000 chars max)
- Upload app icon (512x512)
- Upload feature graphic (1024x500)
- Upload screenshots (2-8 per device type)

### App Content Tab
- Privacy policy URL (from Step 3)
- Ads declaration: Does not contain ads
- Content rating questionnaire
- Target audience: All ages
- Data safety form

### Release Tab
1. Create a new release
2. Upload your signed AAB or APK
3. Add release notes
4. Review and roll out

---

## Step 5: Submit for Review

1. Complete all required sections (check for green checkmarks)
2. Review the pre-launch report
3. Submit for review

**Review typically takes 1-7 days**

---

## Required Assets Checklist

- [ ] Signed release AAB or APK
- [ ] App icon PNG (512x512, max 1024KB)
- [ ] Feature graphic PNG (1024x500)
- [ ] Phone screenshots (2-8 at 1080x1920)
- [ ] Privacy policy hosted at public URL
- [ ] Short description (80 chars)
- [ ] Full description (4000 chars)
- [ ] Content rating questionnaire completed
- [ ] Data safety form completed
- [ ] Target audience declared

---

## Files in This Deploy Directory

```
deploy/
├── DEPLOYMENT_GUIDE.md      (this file)
├── STORE_LISTING.md         (copy-paste content for store listing)
├── PRIVACY_POLICY.md        (privacy policy - markdown version)
├── privacy_policy.html      (privacy policy - host this online)
├── icons/
│   └── app_icon_512x512.svg (convert to 512x512 PNG)
├── graphics/
│   └── feature_graphic_1024x500.svg (convert to 1024x500 PNG)
└── screenshots/
    └── (add your screenshots here)
```

---

## Useful Links

- [Google Play Console](https://play.google.com/console)
- [Play Console Help](https://support.google.com/googleplay/android-developer)
- [Store Listing Best Practices](https://support.google.com/googleplay/android-developer/answer/13393723)
- [Screenshot Guidelines](https://support.google.com/googleplay/android-developer/answer/9866151)
- [Content Rating](https://support.google.com/googleplay/android-developer/answer/9859455)
