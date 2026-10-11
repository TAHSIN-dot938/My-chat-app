# The Horizon — Native Android starter

This adds a native Kotlin + Jetpack Compose Android app under `android/` and a GitHub Actions workflow that builds a debug APK.

## First milestone in this starter
- Purple glassmorphism UI and glowing initials avatars
- Supabase email/password sign-up and sign-in
- Session persistence with refresh-token renewal
- 14-digit Horizon IDs (created by the database trigger)
- Search profiles and send/accept friend requests

This is **not yet the full messaging release**. Persistent chat threads, realtime delivery, media uploads, push notifications, calls, and device-verification flows are later milestones and must be implemented/tested before calling the app complete.

## Build through GitHub Actions
1. Extract/merge the contents of this archive into the existing `~/my-chat-app` repo. Keep the existing `server.js`, `keys.json`, `.env`, and other files.
2. In Termux:
   ```bash
   cd ~/my-chat-app
   git status --short
   git add android .github/workflows/build-android.yml README-ANDROID.md
   git commit -m "Add native Android app starter"
   git push
   ```
3. Open the GitHub repo, choose **Actions**, open **Build The Horizon APK**, and wait for the run to finish green.
4. Open the successful run and download **The-Horizon-debug-apk** from Artifacts. Extract the ZIP to get `app-debug.apk`.

If `git push` asks for credentials, do not paste tokens/passwords into chat. Use GitHub's own authentication flow.

## Supabase notes
- The URL and `sb_publishable_...` key in `app/build.gradle.kts` are public client configuration. A publishable key is expected to be shipped in a client app; it is not an admin credential.
- Never add a Supabase `service_role` key, database password, or Render secret to the Android app or GitHub.
- Supabase email confirmation may be enabled. If so, new users need to confirm their email before signing in.
- Ensure Supabase Auth's password policy and email delivery are configured before public release.
- A debug APK is for testing, not a Play Store release. A release build should be signed securely.

## Package
`com.tahsin.thehorizon`
