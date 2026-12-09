# Calorie Tracker

An Android app for logging calories right when you eat, built in Java with Android Studio for
PROG 1415 (Developing Mobile Applications) at Niagara College.

## What it does

- Pick any day and log a single food or a whole meal with its calories
- See the day's total against a daily goal, how many calories are left or over, and a target
  per meal or snack
- Saved foods and meals fill the dropdowns, most used first, and can be searched, edited or deleted
- Edit any entry, copy it to another day, or delete it
- Browse the history of past days and open any one to review it
- Settings for the default daily goal and meals per day
- Splash and loading screens, and a one-time privacy agreement that can be withdrawn in Settings
- Reopens on the day you were last looking at

Everything is stored on the device in a SQLite database with seven tables (Day, Meal, FoodEntry,
SavedFood, SavedMeal, SavedMealItem, Settings). There is no account, no sign-in and no internet use.

## Built with

Java, Android SDK (min SDK 26, target SDK 36), SQLite, Material Components, Gradle

## Run it

Open the folder in Android Studio, let Gradle sync, then run it on an emulator or an Android device.

`HOW_IT_WORKS.txt` walks through the code one file at a time.
