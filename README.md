# BanglaID 🇧🇩

**All-in-one digital identity & citizen services concept app for Bangladesh** — one app for every card, inspired by Kuwait Mobile ID.

**বাংলাID** — বাংলাদেশের জন্য একটি ধারণামূলক (concept) অ্যাপ, যেখানে সব কার্ড ও নাগরিক সেবা এক অ্যাপেই থাকবে: জাতীয় পরিচয়পত্র, ড্রাইভিং লাইসেন্স, পাসপোর্ট, পরিবার কার্ড, কৃষক কার্ড, স্বাস্থ্য কার্ডসহ সবকিছু।

> ⚠️ **Disclaimer / সতর্কতা:** This is an independent **concept / demo prototype** with **demo data only**. It is **NOT an official government app** and is **not connected** to any government, NID, bank, BRTA, passport or other real service. All names, numbers and records in the app are fictional demo data.
>
> এটি একটি স্বাধীন **কনসেপ্ট/ডেমো প্রোটোটাইপ**, শুধু ডেমো ডেটা দিয়ে তৈরি। এটি **সরকারি অ্যাপ নয়** এবং কোনো সরকারি দপ্তর, এনআইডি, ব্যাংক বা অন্য কোনো আসল সেবার সাথে যুক্ত নয়।

## Features (v1.4)

- **Digital ID & card wallet** — 8+ cards in one wallet (NID, driving licence, e-passport, birth certificate, trade licence, family, farmer, health and more)
- **Expiry dates for every card** — driving licence included, with days-remaining and advance warning before expiry
- **Pending work across offices** — NID-linked concept: see pending applications (BRTA, passport office, land office, family card) with status, progress and updates
- **Renew from the app** — renew flow with fee, new validity and fingerprint confirmation
- **QR Verify** — verify another person's BanglaID by QR / code (demo)
- **Family cards** — add family members and keep their cards in the same app
- **Card Share** — share a card with permission levels (verify-only / view-only / full), expiry (1/7/30 days) and revoke anytime
- **Approval centre** — bank/SIM permission requests; verified info is shared only after you tap Allow
- **Biometric fingerprint lock** — real platform BiometricPrompt, auto-lock, lock-now
- **Bangla / English** bilingual UI, dark mode, ministry services hub, payments demo

## Tech

Native Android — Kotlin + Jetpack Compose, Material 3. No SQL database; demo data is stored locally (SharedPreferences). No API keys required.

## Build

Prerequisites: [Android Studio](https://developer.android.com/studio) (recent version) with Android SDK 36.

Binary assets (fonts, images, launcher icons, Gradle wrapper jar) are stored base64-encoded under `assets-base64/` in this repository. Restore them once before building:

```sh
python3 restore-assets.py
```

Then open the project in Android Studio and run, or from the command line:

```sh
./gradlew assembleDebug
```

Notes:

- Dependencies resolve from Google Maven / Maven Central (see `settings.gradle.kts`).
- Debug builds use Android Studio's default debug signing. For a release build, create your own keystore and signing config — never commit keystores or passwords.
- `.env.example` is a placeholder from the original AI Studio template; the app does not need a Gemini API key to run.

## License

[MIT](LICENSE) © 2026 Shakawat Hossain

## Author

**Shakawat Hossain (SHAKAWAT)** — hobby project, built for learning and for the idea of one digital ID for every Bangladeshi citizen.
