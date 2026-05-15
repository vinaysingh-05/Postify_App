# Postify — Android (Kotlin + Jetpack Compose)

A faithful 1-to-1 conversion of the Postify React/TypeScript UI to a native Android app
built with **Kotlin** and **Jetpack Compose**.

---

## Screens converted

| React component     | Kotlin file                          |
|---------------------|--------------------------------------|
| `App.tsx`           | `NavGraph.kt` + `MainActivity.kt`   |
| `LoginScreen.tsx`   | `LoginScreen.kt`                     |
| `SignupScreen.tsx`  | `SignupScreen.kt`                    |
| `HomeFeed.tsx`      | `HomeFeedScreen.kt`                  |
| `CreatePost.tsx`    | `CreatePostScreen.kt`                |
| `ProfileScreen.tsx` | `ProfileScreen.kt`                   |

---

## Architecture

```
app/src/main/java/com/example/postify/
├── MainActivity.kt                 ← entry point, sets theme & NavGraph
├── data/
│   └── Models.kt                   ← Post data class + MockData
├── navigation/
│   └── NavGraph.kt                 ← all routes (LOGIN, SIGNUP, HOME, CREATE, PROFILE)
└── ui/
    ├── theme/
    │   ├── Theme.kt                ← PostifyTheme, color scheme (#6366f1 indigo)
    │   └── Typography.kt           ← text styles
    ├── components/
    │   ├── BottomNavBar.kt         ← shared bottom navigation bar
    │   └── PostifyTextField.kt     ← reusable styled text field
    └── screens/
        ├── LoginScreen.kt
        ├── SignupScreen.kt
        ├── HomeFeedScreen.kt
        ├── CreatePostScreen.kt
        └── ProfileScreen.kt
```

---

## Key library mapping (React → Android)

| React / Web                        | Android equivalent                         |
|------------------------------------|--------------------------------------------|
| React Router (`<Route>`)           | `Navigation Compose` + `NavHost`           |
| `useState`                         | `remember { mutableStateOf() }`            |
| `<img>`                            | `AsyncImage` (Coil 3)                      |
| Tailwind `grid grid-cols-3`        | `LazyVerticalGrid(GridCells.Fixed(3))`     |
| Tailwind `flex flex-col`           | `Column` / `Row`                           |
| Tailwind `rounded-xl`              | `RoundedCornerShape(12.dp)`                |
| `#6366f1` brand color              | `Indigo500 = Color(0xFF6366F1)`            |
| `<input type="file" accept="image/*">` | `rememberLauncherForActivityResult(GetContent())` |
| `lucide-react` icons               | `material-icons-extended`                  |

---

## Getting started

1. Open the project in **Android Studio Ladybug** (or newer).
2. Let Gradle sync finish.
3. Run on an emulator or physical device (minSdk 26 / Android 8.0+).

> The app loads all images from Unsplash/DiceBear URLs, so an internet connection is required.

---

## Dependencies

| Library                          | Version   | Purpose                              |
|----------------------------------|-----------|--------------------------------------|
| Compose BOM                      | 2024.12   | Compose UI, Material 3               |
| Navigation Compose               | 2.8.5     | Screen routing                       |
| Coil 3 + OkHttp                  | 3.0.4     | Network image loading                |
| Material Icons Extended          | (BOM)     | Home / AddBox / Favorite icons       |
| Activity Compose                 | 1.9.3     | `rememberLauncherForActivityResult`  |
| Lifecycle ViewModel Compose      | 2.8.7     | Future ViewModel integration         |
