# W10-MOBILE

A lightweight Windows 10-inspired Android desktop environment, designed first for entry-level devices such as Vivo Y20/Y20g (3 GB RAM).

## Current milestone: 0.1.0
- Windows-inspired desktop, Start menu, and taskbar
- Multi-window desktop panels and persistent dark-mode setting
- Notepad with local saving and calculator
- File Manager using Android's Storage Access Framework (user-selected folders)
- Built-in lightweight WebView browser with tabs, bookmarks, downloads, and basic user-script/tracker-blocking controls
- Live wallpaper service

## Chrome Web Store extensions
Android WebView does **not** support Chrome extensions. The built-in W10 browser therefore cannot install or execute Chrome Web Store extensions.

The **Open with extensions** action hands the current page to Titanium Browser for Android (package: `io.github.jqssun.helium`) when it is installed. Titanium is a separate Android app; it is not embedded in a W10 desktop window. Its project documents support for installing extensions from the Chrome Web Store:
https://github.com/jqssun/android-titanium-browser

## Build
Open this repository in Android Studio with JDK 17 and Android SDK 35, then run the `:app` configuration.

Target SDK: 34 · Minimum SDK: 24 · Kotlin + Jetpack Compose.

## Roadmap
1. Test all desktop panels on real low-memory Android hardware
2. Improve File Manager operations and folder navigation
3. Improve browser tab isolation and browser controls
4. Investigate a maintainable, embeddable Chromium engine with extension support; this is not implemented yet
5. Polish settings, accessibility, and performance

This project is an Android launcher-style desktop app, not a replacement Android OS or a full Windows installation.
