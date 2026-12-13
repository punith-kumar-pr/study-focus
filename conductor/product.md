# Product Definition: Study Focus App

## Vision
A genuine native Android application that transforms a smartphone into a distraction-free environment for studying, working, and maintaining concentration. It acts as a minimalist Android launcher combined with a robust focus-session management and distraction-reduction system.

## Design Philosophy
- **Vibe:** Minimalist, calm, premium, lightweight, and distraction-free.
- **Palette:** 
  - Dark Mode: Deep charcoal and forest green.
  - Light Mode: Warm ivory and off-white.
  - Accents: Muted sage green.
- **Typography:** Modern, clean (e.g., Inter).
- **Avoid:** Excessive gradients, cards, heavy illustrations, unnecessary animations, bright colors, cluttered dashboards, ads, or excessive text.

## Core Features
1. **Onboarding:** Guides the user through setting up the launcher, selecting essential apps, and granting permissions.
2. **Home Dashboard:** Clean dashboard showing total focus time, progress, and a prominent "Start Focus" button.
3. **Focus Configuration:** Customizable focus durations (25 to 120 mins, custom), profiles (Light, Deep, Study), and options (DND, allowed apps).
4. **Custom Android Launcher:** The heart of the app. Replaces the default home screen with a minimalist grid of allowed apps and a focus session countdown. Provides distinct normal and focus modes.
5. **Essential Application Manager:** Categorized app selection (whitelist) using Android's PackageManager, allowing users to choose permitted apps.
6. **Focus Session Engine:** Reliable, persistent timing system using `SystemClock.elapsedRealtime()` and local Room database, resilient to app termination or device restarts.
7. **Distraction Management:** Best-effort usage monitoring (via `UsageStatsManager`) and intentional exit friction. Records distraction attempts.
8. **Notification Management:** Android Do Not Disturb (DND) integration to silence non-essential interruptions.
9. **Break Mode & Statistics:** Post-session summaries, customizable breaks, and a minimalistic statistics dashboard.
10. **Scheduling:** Recurring focus schedules using exact alarms and appropriate background scheduling APIs.

## Privacy & Limitations
- **Offline First:** No mandatory registration, cloud accounts, remote tracking, or ad SDKs. All data is kept locally.
- **System Limitations:** Works within normal Android boundaries. Cannot universally block all apps; uses `UsageStatsManager` for monitoring and graceful return to the launcher without exploiting root or hidden APIs.
