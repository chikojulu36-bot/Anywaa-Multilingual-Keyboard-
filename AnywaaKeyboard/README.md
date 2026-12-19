# Anywaa Keyboard — Android Studio Project

A native Kotlin Android keyboard (`InputMethodService`) built for typing **Anywaa (Dha Anywaa)**, **English**, and **Amharic (አማርኛ)** across all Android apps (WhatsApp, Facebook, Messages, Chrome, Gmail, etc.).

---

## 1. Prerequisites (For Beginners)

1. Install **Android Studio** (Ladybug or newer) from [developer.android.com/studio](https://developer.android.com/studio).
2. During first launch, let Android Studio finish downloading the **Android SDK (API 35)** and **JDK 17**.

---

## 2. How to Open & Build the Project

1. Extract `AnywaaKeyboard-AndroidStudio.zip` to a folder on your computer (for example `Documents/AnywaaKeyboard`).
2. Open **Android Studio** -> click **Open** -> select the `AnywaaKeyboard` folder (the folder containing `settings.gradle.kts`).
3. Wait 1–3 minutes for **Gradle Sync** to finish at the bottom right.

---

## 3. How to Build an Installable APK

### Option A: Quick Debug APK (Fastest for testing on your Samsung phone)
1. In Android Studio's top menu, click **Build** -> **Build Bundle(s) / APK(s)** -> **Build APK(s)**.
2. When the notification says *APK(s) generated successfully*, click **locate**.
3. Copy `app/build/outputs/apk/debug/app-debug.apk` to your Samsung phone (via USB cable, Google Drive, or Nearby Share) and tap it to install.

### Option B: Signed Release APK (For sharing or Google Play)
1. Click **Build** -> **Generate Signed Bundle / APK...**
2. Choose **APK** -> click **Next**.
3. Click **Create new...** to create a keystore file (save the password safely), then click **Next**.
4. Select **release** and click **Create**.
5. Find your APK at `app/release/app-release.apk`.

### Option C: Build from a Terminal
From the project folder, run `./gradlew testDebugUnitTest assembleDebug` on Linux/macOS, or `gradlew.bat testDebugUnitTest assembleDebug` on Windows. The installable debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

---

## 4. Step-by-Step Testing on a Samsung Android Phone (One UI)

### Step A: Connect & Run from Android Studio (or install the APK)
1. On your Samsung phone, open **Settings** -> **About phone** -> **Software information**.
2. Tap **Build number** 7 times until *"Developer mode has been turned on"* appears.
3. Go back to **Settings** -> **Developer options** -> enable **USB debugging**.
4. Plug your Samsung phone into your computer with a USB cable and tap **Allow** on the phone's *"Allow USB debugging?"* prompt.
5. In Android Studio, select your Samsung device in the top device dropdown and press the green **Run (▶)** button.

### Step B: Enable & Select Anywaa Keyboard on Samsung
1. Open the **Anywaa Keyboard** app on your Samsung phone.
2. Tap **Open Keyboard Settings** (or manually open **Settings** -> **General management** -> **Keyboard list and default**).
3. Turn ON **Anywaa Keyboard** (accept Android's standard system warning for third-party keyboards).
4. Return to the app and tap **Choose Anywaa Keyboard** (or tap **Default keyboard** in Samsung's *Keyboard list and default* screen) and pick **Anywaa Keyboard**.
5. Tap the **"3. Test Typing Here"** text box inside the app to verify:
   - Dedicated Anywaa keys: `ä`, `ë`, `ï`, `ö`, `ø`, `j`, `dh`, `th`, `ny`, `nh`, `ng`
   - Shift (`⇧`) produces `Ä`, `Ø`, `Dh`, `Th`, `Ny`, `Nh`, `Ng`; double-tap Shift locks `DH`, `TH`, `NY`, `NH`, `NG`
   - Long-press keys (`a`, `e`, `i`, `o`, `d`, `t`, `n`) for alternate popup selection
   - Switch between **Anywaa**, **English**, and **አማርኛ (Amharic)** from the top bar or globe (`🌐`) key.
6. Open **WhatsApp**, **Facebook**, or **Samsung Messages** and type a message in Anywaa, English, and Amharic.

---

## 5. Privacy Commitment
- Requests **zero** permissions in `AndroidManifest.xml` (no internet, no contacts, no storage, no microphone).
- All key processing and word prediction run strictly on your device. Words learned for predictions and next-word patterns are stored only in the app's private preferences and are never uploaded. Learning and suggestions are disabled in password and no-personalized-learning fields.

## 6. Bundled Prediction Dictionaries
- English and Amharic each include 1,000 unique bundled words. Anywaa predictions continue to learn words and next-word patterns from typing on this device.
- English words are selected from SCOWL U.S. English (small, size 35), release `rel-2026.02.25`. Amharic words are selected from the Ge'ez Frontier Foundation NMSU-Say dictionaries, including nouns, adjectives, adverbs, and verbs.
- Sources, pinned revisions, attribution, and required license notices are included in [`app/src/main/assets/WORDLISTS-LICENSES.txt`](app/src/main/assets/WORDLISTS-LICENSES.txt).
