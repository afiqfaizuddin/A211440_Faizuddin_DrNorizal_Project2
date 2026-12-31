# EcoFind (Project 2)

**Find. Recycle. Sustain.**

An Android app that helps users find real recycling places nearby and share information with their community. Built with Kotlin and Jetpack Compose for TTTM2213 Mobile Programming at Universiti Kebangsaan Malaysia (UKM).

**SDG 11: Sustainable Cities and Communities**

## Problem Statement

Project 1 provides basic recycling information and navigation, but users also need updated recycling centre locations and a way to share information with the community. Project 2 adds GPS, external API data, local database storage and Firebase Firestore.

## Features

- **Find Centres:** searches OpenStreetMap for recycling places within 5, 10 or 25 km and filters them by material
- **Centre details:** shows accepted materials and opening hours (when listed), opens the location in a map app, and lets you save, visit or recommend it
- **My Centres:** saved centres and visit history, available offline
- **Community Board:** recommended centres and reported issues shared through Firestore
- **Report an Issue:** records a problem, can fill in your GPS coordinates, and can share or delete the report
- **Recycling Value:** calculates earnings and keeps a recycling log
- **Recycle Guide:** checks how to recycle common items
- **Profile:** name, state and dark mode

## Tech Stack

| Area | Technology |
|---|---|
| Language and UI | Kotlin, Jetpack Compose, Material Design 3 |
| Navigation and state | Jetpack Compose Navigation, ViewModel, StateFlow, Coroutines |
| Local storage | Room Database |
| Web API | Retrofit, OkHttp, Gson, Overpass API |
| Location | Google Fused Location Provider |
| Cloud | Firebase Firestore |

## How It Works

```
Compose screens  ->  EcoFindViewModel  ->  EcoFindRepository    ->  Room
                                       ->  Overpass API         ->  OpenStreetMap data
                                       ->  CommunityRepository  ->  Firebase Firestore
```

- If the first Overpass server is busy or unreachable, the app tries a second one.
- Centres marked as private in OpenStreetMap are hidden.

## Project Structure

Main source files in `app/src/main/java/com/example/a211440_faizuddin_drnorizal_project2/`:

```
MainActivity.kt            Entry point and Home screen
EcoFindApp.kt, Screen.kt   Navigation
EcoFindViewModel.kt        App state and logic
UserData.kt                Data classes and Room entities
EcoFindDatabase.kt         Room database
EcoFindDao.kt              Database queries
EcoFindRepository.kt       Local data access
OverpassApi.kt             Retrofit service and data mapping
LocationHelper.kt          Location permission and GPS
CommunityRepository.kt     Firestore access
*Screen.kt                 UI screens
ui/theme/                  Colours, typography and theme
```

## Getting Started

1. Clone this repository and open it in Android Studio.
2. Set up Firebase:
   - Create a project in the [Firebase Console](https://console.firebase.google.com).
   - Add an Android app with the package name `com.example.a211440_faizuddin_drnorizal_project2`.
   - Download `google-services.json` into the `app/` folder.
   - Create a Firestore database and set security rules that allow the app to read and create posts in `community_posts`.
3. Sync Gradle.
4. Run the app on a device or emulator with internet access and location turned on.

## Permissions

- **Internet:** to search for centres and use the Community Board
- **Location:** to find centres near you and fill in report locations

## Notes

- Results depend on what has been mapped in OpenStreetMap, so some areas may show few or no centres.
- The database uses destructive migration, so a change to the database version clears local data.
- The app has no user sign-in.

## Credits

Map data © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright), accessed through the [Overpass API](https://wiki.openstreetmap.org/wiki/Overpass_API).
