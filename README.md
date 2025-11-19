# 🎮 Pokemon CMP - Compose Multiplatform App

A modern, cross platform Pokemon encyclopedia built with Kotlin Multiplatform and Jetpack Compose. Browse, search, and explore detailed information about 151 Pokemon from Generation I.

<div align="center">
  <img src="https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin Multiplatform" />
  <img src="https://img.shields.io/badge/Jetpack-Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Platform-Android%20%7C%20iOS-success?style=for-the-badge" alt="Platform" />
</div>

## ✨ Features

### 🔍 Core Features
- **Pokemon List**: Browse all 151 Generation I Pokemon with beautiful card layouts
- **Advanced Search**: Real-time search by Pokemon name
- **Smart Filtering**: Filter Pokemon by type (Fire, Water, Grass, Electric, etc.)
- **Flexible Sorting**: Sort by number (ascending/descending) or name (A-Z/Z-A)
- **Detailed View**: Comprehensive Pokemon information including:
  - High-quality official artwork
  - Physical stats (Height, Weight)
  - Base experience points
  - Battle statistics (HP, Attack, Defense, Special Attack, Special Defense, Speed)
  - Available abilities

### 💾 Performance Features
- **Offline Database**: Browse previously loaded Pokemon without internet connection
- **SQLDelight Storage**: Type-safe, cross-platform local database
- **Smart Caching**: 6-hour cache validity with automatic refresh
- **Optimized Loading**: Concurrent API requests with semaphore-based rate limiting
- **Smooth Animations**: Beautiful page transitions and UI animations

## 🎨 Screenshots

<div align="center">
  <img src="screenshots/list.png" alt="Pokemon list screen" width="45%" />
  <img src="screenshots/detail.png" alt="Pokemon detail screen" width="45%" />
</div>

## 🏗️ Architecture

This project follows **Clean Architecture** principles with clear separation of concerns:

```
├── presentation/          # UI Layer (Compose UI, ViewModels)
│   ├── list/             # Pokemon list screen
│   └── detail/           # Pokemon detail screen
├── domain/               # Business Logic Layer
│   ├── model/            # Domain models
│   ├── repository/       # Repository interfaces
│   └── usecase/          # Use cases
├── data/                 # Data Layer
│   ├── remote/           # API service (PokeAPI)
│   ├── cache/            # Local caching (Okio)
│   └── repository/       # Repository implementations
└── di/                   # Dependency Injection
```

### Design Patterns
- **MVVM (Model View ViewModel)**: Presentation layer architecture
- **Repository Pattern**: Data access abstraction
- **Use Case Pattern**: Business logic encapsulation
- **Dependency Injection**: Manual DI with object graph

## 🛠️ Technologies & Libraries

### Core Framework
- **[Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html)** - Share code between Android and iOS
- **[Jetpack Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/)** - Modern declarative UI framework

### Networking & Data
- **[Ktor Client 2.3.9](https://ktor.io/docs/client.html)** - HTTP client for API requests
  - OkHttp engine (Android)
  - Darwin engine (iOS)
  - Content negotiation with JSON serialization
- **[Kotlinx Serialization](https://github.com/Kotlin/kotlinx.serialization)** - JSON parsing
- **[PokeAPI](https://pokeapi.co/)** - Pokemon data source

### Image Loading
- **[Coil 2.5.0](https://coil-kt.github.io/coil/)** - Android image loading
  - Production-ready and stable
  - Built-in caching
  - Crossfade animations
- **[Kamel 1.0.0-beta.2](https://github.com/Kamel-Media/Kamel)** - iOS image loading
  - KMP-optimized for iOS
  - Loading and error states
  - Async image support

### Storage
- **[SQLDelight 2.0.1](https://cashapp.github.io/sqldelight/)** - Type-safe Kotlin Multiplatform database
  - Cross-platform SQL database (Android SQLite, iOS Native)
  - Generated type-safe Kotlin APIs from SQL
  - Automatic schema validation
  - Coroutine support for async operations

### UI Components
- **Material 3** - Modern Material Design components
- **Material Icons Extended** - Comprehensive icon library
- **Coroutines** - Asynchronous programming

## 📋 Prerequisites

- **JDK 17** or higher
- **Android Studio Hedgehog (2023.1.1)** or newer
- **Xcode 15+** (for iOS development)
- **CocoaPods** (for iOS dependencies)

## 🚀 Installation & Setup

### 1. Clone the Repository
```bash
git clone https://github.com/yourusername/cmp-pokemon.git
cd cmp-pokemon
```

### 2. Android Setup

#### Using Android Studio
1. Open Android Studio
2. Select **File > Open** and choose the project directory
3. Wait for Gradle sync to complete
4. Select `composeApp` run configuration
5. Click **Run** (or press `Shift + F10`)

#### Using Command Line
```bash
# Build the project
./gradlew :composeApp:assembleDebug

# Install on connected device
./gradlew :composeApp:installDebug

# Run on emulator
./gradlew :composeApp:run
```

### 3. iOS Setup

#### Requirements
```bash
# Install CocoaPods (if not already installed)
sudo gem install cocoapods

# Install pods
cd iosApp
pod install
cd ..
```

#### Using Xcode
1. Open `iosApp/iosApp.xcworkspace` in Xcode
2. Select your target device or simulator
3. Click **Run** (or press `Cmd + R`)

#### Using Command Line
```bash
# Open in Xcode
open iosApp/iosApp.xcworkspace

# Or build from command line
xcodebuild -workspace iosApp/iosApp.xcworkspace \
           -scheme iosApp \
           -configuration Debug \
           -destination 'platform=iOS Simulator,name=iPhone 15'
```

## 🎯 Usage Guide

### Home Screen
- **Browse**: Scroll through the grid of Pokemon cards
- **Search**: Tap the search bar and type a Pokemon name
- **Filter**: Tap "Filters & Sort" button to open the filter dialog
  - Select Pokemon type (Fire, Water, Grass, etc.)
  - Choose sort order (Number ↑↓, Name A-Z)
  - Tap "Apply Filters" to confirm
- **Reset**: Tap "Reset All" to clear filters and search

### Detail Screen
- **View Stats**: See comprehensive Pokemon information
- **Scroll**: Swipe up to view all stats and abilities
- **Navigate Back**: Tap the back arrow or swipe from left edge

### Offline Mode
- Previously loaded Pokemon are cached for 6 hours
- Browse cached data without internet connection
- Pull to refresh when online to update data

## 📁 Project Structure

```
cmp-pokemon/
├── composeApp/                    # Shared Compose UI code
│   └── src/
│       ├── commonMain/kotlin/     # Shared Kotlin code
│       │   ├── data/              # Data layer
│       │   ├── domain/            # Domain layer
│       │   ├── presentation/      # ViewModels
│       │   ├── ui/                # Compose UI
│       │   ├── di/                # Dependency injection
│       │   └── platform/          # Platform abstractions
│       ├── androidMain/           # Android-specific code
│       └── iosMain/               # iOS-specific code
├── iosApp/                        # iOS application wrapper
├── gradle/                        # Gradle wrapper
├── build.gradle.kts              # Root build configuration
└── settings.gradle.kts           # Project settings
```

## 🔧 Configuration

### API Configuration
The app uses the public PokeAPI (no API key required):
- Base URL: `https://pokeapi.co/api/v2`
- Pokemon images are loaded from API response with fallback strategy:
  1. `sprites.other.home.front_default` (High-quality home sprites)
  2. `sprites.other.official-artwork.front_default` (Official artwork)
  3. `sprites.front_default` (Default sprites)
  4. GitHub CDN fallback: `https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/{id}.png`

### Database & Cache Configuration
Located in `PokemonCache.kt`:
```kotlin
private val ttlMillis = 6 * 60 * 60 * 1000L // 6 hours
```
Modify `ttlMillis` to change cache duration.

Database schema defined in `Pokemon.sq` with tables:
- `PokemonEntity` - Core Pokemon data
- `PokemonType` - Pokemon types
- `PokemonStat` - Battle statistics
- `PokemonAbility` - Available abilities

### Rate Limiting
Located in `PokemonService.kt`:
```kotlin
val semaphore = Semaphore(6) // Max 6 concurrent requests
```
Adjust semaphore value to change concurrent request limit.

## 🧪 Testing

```bash
# Run Android unit tests
./gradlew :composeApp:testDebugUnitTest

# Run Android instrumented tests
./gradlew :composeApp:connectedAndroidTest

# Run iOS tests
xcodebuild test -workspace iosApp/iosApp.xcworkspace \
                -scheme iosApp \
                -destination 'platform=iOS Simulator,name=iPhone 15'
```

## 📦 Build & Release

### Android Release Build
```bash
# Generate signed APK
./gradlew :composeApp:assembleRelease

# Generate signed AAB (for Play Store)
./gradlew :composeApp:bundleRelease
```

### iOS Release Build
1. Open `iosApp/iosApp.xcworkspace` in Xcode
2. Select **Product > Archive**
3. Follow App Store submission guidelines

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

### Code Style
- Follow [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html)
- Use meaningful variable and function names
- Add comments for complex logic
- Keep functions small and focused

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- **[PokeAPI](https://pokeapi.co/)** - Free Pokemon data API
- **[JetBrains](https://www.jetbrains.com/)** - Kotlin Multiplatform & Compose Multiplatform
- **Pokemon Company** - Pokemon artwork and data
- **Community** - All open-source library contributors

---
