# YouTube Search
Sohila Adel Al-Ashqar | 2320223290 | Mobile App Development 2 | Assignment 2

This Java app searches YouTube Data API v3 for up to 10 videos. Each RecyclerView card shows the thumbnail, title, channel, publication time and description. Select Relevance, View Count or Rating before pressing Search.

## Setup
1. Open the project folder containing settings.gradle.kts in Android Studio. Install Android SDK 37 and use the bundled Gradle JDK.
2. Create api.properties next to settings.gradle.kts if it is missing. Add one line replacing the placeholder with a valid YouTube Data API v3 key.
   `YOUTUBE_API_KEY=YOUR_KEY`
3. Sync Gradle and run the app configuration on a device or emulator with Android 8.0 (API 26) or higher and internet access.
4. Keep api.properties out of Git. Do not publish compiled builds containing the key.

## Try it
Search for Android, scroll through the results, then change the sort order and search again. Try empty input, a random string with no matches and a search while offline to check the messages.
