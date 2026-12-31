# EcoFind (Project 1)

**Find. Recycle. Sustain.**

An Android app that encourages recycling, built with Kotlin and Jetpack Compose for TTTM2213 Mobile Programming at Universiti Kebangsaan Malaysia (UKM).

**SDG 11: Sustainable Cities and Communities**

## Problem Statement

Many households throw recyclable items into general waste because they do not know what can be recycled, where the nearest recycling centre is, or that recycling can earn them money. This increases landfill waste and pollution and wastes useful materials.

## Features

| Screen | What it does |
|---|---|
| Home | Greeting, quick actions, a recycling tip and an expandable "Your Impact" card (items recycled, money earned, visits) |
| Find Centres | Lists sample recycling centres filtered by your state, with an option to show all states, and records visits |
| Recycle Guide | Checks how to recycle common items such as plastic, paper, cans and glass |
| Recycling Value | Calculates earnings from the number of items and keeps a recycling log |
| Report an Issue | Reports overflowing bins, illegal dumping, litter or broken facilities |
| Profile | Sets your name and state, and toggles dark mode |

### Item rates used in the app

| Item | Rate per item |
|---|---|
| Plastic bottle | RM 0.05 |
| Paper / newspaper | RM 0.03 |
| Aluminium can | RM 0.10 |
| Glass bottle | RM 0.08 |

## Tech Stack

- Kotlin
- Jetpack Compose and Material Design 3
- Jetpack Compose Navigation
- ViewModel with Compose state

## Project Structure

Main source files in `app/src/main/java/com/example/a211440_faizuddin_drnorizal_project1/`:

```
MainActivity.kt            Entry point and Home screen
EcoFindApp.kt              Scaffold, navigation bar and NavHost
Screen.kt                  Navigation routes
EcoFindViewModel.kt        Shared app state and logic
UserData.kt                Data classes and sample data
FindCentresScreen.kt
RecyclingGuideScreen.kt
RecyclingValueScreen.kt
ReportIssueScreen.kt
ProfileScreen.kt
ui/theme/                  Colours, typography and theme
```

## Getting Started

1. Clone this repository.
2. Open the project folder in Android Studio.
3. Wait for Gradle sync to finish.
4. Run the app on an emulator or an Android device.

## Current Limitations

- Recycling centres and distances are sample data. The nearest centre card on Home is also fixed.
- Data is kept in memory only, so it is lost when the app process ends.

These are addressed in part by Project 2, which adds GPS, live centre data and local storage.

## Author

**Faizuddin Afiq bin Mohd Shah** (A211440)
Programme: TTTM2213
Instructor: Dr. Norizal

## AI Assistance Acknowledgement

AI tools, including ChatGPT and Claude, were used to help with programming concepts, troubleshooting, implementation and documentation. All implementations were reviewed and tested as part of the development process.
