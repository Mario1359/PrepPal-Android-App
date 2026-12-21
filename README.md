# PrepPal – Android Recipe and Meal Planning App

## Project Overview

PrepPal is an Android application developed as part of my Mobile Applications coursework. The aim of the project is to help users discover recipes, save their favourites, organise weekly meals and create shopping lists.

The application was developed using Kotlin and Android Studio.

## Main Features

- **Recipe Search:** Search for recipes using TheMealDB API.
- **Recipe Details:** View ingredients, measurements, images and cooking instructions.
- **Favourites:** Save and remove recipes using local database storage.
- **Weekly Meal Planner:** Assign saved recipes to different days of the week.
- **Shopping List:** Automatically generate ingredients from the weekly meal plan, group duplicate ingredients and track purchased items.
- **Share Recipe:** Share recipe information through Gmail, Messages and other supported Android applications.
- **Navigation:** Move between application sections using the bottom navigation bar and Android Back button.

## Technologies Used

- Kotlin
- Jetpack Compose and Material 3
- Retrofit and TheMealDB API
- Room Database (SQLite)
- MVVM Architecture
- Kotlin Coroutines
- Android Intents
- JUnit for unit testing

## Running the Application

1. Download or clone this repository.
2. Open the project in Android Studio.
3. Allow Gradle to synchronise and download the required dependencies.
4. Connect an Android device with USB debugging enabled or start an Android emulator.
5. Select the `app` run configuration and press Run.

An internet connection is required to search for new recipes. Saved information is stored locally using Room.

## Testing

The application was tested using Android Studio's emulator and physical Android devices.

Manual testing covered recipe searching, saving favourites, weekly meal planning, shopping list generation, recipe sharing and navigation.

Four JUnit tests were also created to check the shopping-list grouping logic. All four tests passed during development.

## Future Improvements

Possible future improvements include supporting multiple meals per day, allowing users to add shopping items manually and improving ingredient quantity calculations.

## Project Information

Developed for CS6051 Mobile Applications coursework.

**Developer:** Mario Stefanov