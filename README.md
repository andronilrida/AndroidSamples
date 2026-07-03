# News Dev

A modern, offline-first Android news application built with Jetpack Compose, showcasing modern Android development practices, clean architecture, and robust error handling.

## 🚀 Features

- **Real-time News Feed**: Browse top headlines powered by the NewsAPI.
- **Advanced Search**: Search for articles across a vast range of topics.
- **Offline Support**: Read previously fetched articles even without an internet connection, thanks to Room-based caching.
- **Pagination**: Smooth infinite scrolling implemented with Paging 3 and `RemoteMediator`.
- **Bookmarking**: Save your favorite articles locally to read them later.
- **Deep Linking & Navigation**: Type-safe navigation with argument passing for article details.
- **Background Sync**: Automated news updates in the background using `WorkManager`.
- **Standardized Error Handling**: Centralized `ErrorHandler` to categorize network and HTTP exceptions for consistent UI feedback.
- **Analytics Tracking**: Integrated `AnalyticsTracker` for logging events and errors.

## 🛠 Tech Stack

- **UI**: [Jetpack Compose](https://developer.android.com/jetpack/compose) (100% Declarative UI)
- **Architecture**: MVVM + Clean Architecture
- **Dependency Injection**: [Hilt](https://developer.android.com/training/dependency-injection/hilt-android)
- **Networking**: [Retrofit](https://square.github.io/retrofit/) & [Moshi](https://github.com/square/moshi)
- **Database**: [Room](https://developer.android.com/training/data-storage/room) (Offline Caching)
- **Paging**: [Paging 3](https://developer.android.com/topic/libraries/architecture/paging/v3-paged-data) (RemoteMediator)
- **Async**: [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) & [Flow](https://kotlinlang.org/docs/flow.html)
- **Image Loading**: [Coil](https://coil-kt.github.io/coil/)
- **Background Tasks**: [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)
- **Navigation**: [Navigation Compose](https://developer.android.com/jetpack/compose/navigation)

## 🏗 Architecture

The project follows the principles of **Clean Architecture** to ensure separation of concerns and testability:

- **`ui`**: Compose screens, ViewModels, and navigation logic.
- **`domain`**: Business logic, use cases (implicit in repository), and model definitions.
- **`data`**: Implementation of repositories, API services, Room database, Mappers, and Paging sources.
- **`di`**: Hilt modules for providing dependencies.

## 🧪 Testing

The project includes a comprehensive test suite covering all layers:

- **Unit Tests**:
    - `ViewModels`: State management and Flow emissions tested with **Turbine**.
    - `Repositories & Paging`: Data flow and error handling verified with **Mockito**.
    - `Mappers & Utilities`: Logic validation for DTO/Entity transformations.
    - `API`: Network request/response validation using **MockWebServer**.
- **Instrumented Tests**:
    - `DAO`: Database operations (Room) tested in-memory.
    - `UI Components`: UI behavior validation using **Compose Test Rule**.

To run unit tests:
```bash
./gradlew test
```

To run instrumented tests:
```bash
./gradlew connectedAndroidTest
```

## ⚙️ Setup

1.  **Get an API Key**: Sign up at [NewsAPI.org](https://newsapi.org/) to get your free API key.
2.  **Add API Key**: Open `local.properties` in the root directory and add:
    ```properties
    NEWS_API_KEY=your_api_key_here
    ```
3.  **Build**: Sync the project with Gradle and run the app.

## 📱 Screenshots

| News Feed | Article Detail | Bookmarks |
|---|---|---|
| *Feed Placeholder* | *Detail Placeholder* | *Bookmarks Placeholder* |

---
Developed as a showcase for modern Android development. 🚀
