# CareTrack Architecture Guide

This document explains the architectural structure, data flow, persistence strategy, dependency injection, and extension guidelines for **CareTrack**.

---

## 1. Overall Architecture

CareTrack follows **Clean Architecture** layered with **MVVM (Model-View-ViewModel)** and **Unidirectional Data Flow (UDF)** inside a single modularized `:app` Gradle module:

- **`core/`** — Shared cross-cutting infrastructure:
  - `common/`: Structured logging (`CareTrackLogger`), date/time formatting (`DateTimeUtils`), validation outcomes (`ValidationResult`).
  - `designsystem/`: Material 3 light/dark themes, color tokens, typography, spacing, and reusable Compose UI components (`CareTrackCard`, `StatusBadge`, `InteractiveLineChart`, `WeeklyBarChart`, `EmptyStateView`).
  - `database/`: Room database (`CareTrackDatabase`), entities, DAOs, type converters, schema export (`app/schemas/`), and initial sample data seeder (`DatabaseSeeder`).
  - `datastore/`: `UserPreferencesDataStore` backed by Jetpack DataStore Preferences.
  - `navigation/`: Navigation Compose route definitions (`CareTrackRoutes`, `TopLevelDestination`), `CareTrackNavHost`, and `CareTrackBottomBar`.
  - `notification/`: `ReminderNotifier` interface, `ReminderNotificationHelper`, and `ReminderAlarmReceiver` for local notifications and Android 13+ permission handling.
  - `di/`: Hilt modules binding repositories, DAOs, dispatchers, and data sources.
- **`domain/`** — Pure Kotlin business models, repository contracts, and use cases (`GetDashboardSummaryUseCase`, `SaveHealthReadingUseCase`, `SaveReminderUseCase`, `EvaluateHealthStatusUseCase`). Has zero dependency on Android UI or Room.
- **`data/`** — Implementations of domain repository interfaces (`HealthReadingRepositoryImpl`, `ReminderRepositoryImpl`, `ActivityRepositoryImpl`, `UserPreferencesRepositoryImpl`), entity/domain mappers, and modular external sources (`ActivityDataSource` / `MockActivityDataSource`).
- **`feature/`** — Vertical feature packages (`dashboard`, `metrics`, `readings`, `reminders`, `activity`, `profile`), each owning its Screen/Route composables, `@HiltViewModel`, and immutable UI state.

### Architecture Diagram

```mermaid
flowchart TB
    subgraph UI["Presentation Layer (Jetpack Compose + Material 3)"]
        Main["MainActivity & CareTrackNavHost"]
        Screens["Feature Screens<br/>Dashboard | Metrics | Readings | Reminders | Activity | Profile"]
        VMs["Hilt ViewModels<br/>Expose Immutable StateFlow&lt;UiState&gt;"]
    end

    subgraph Domain["Domain Layer (Pure Kotlin)"]
        UCs["Use Cases<br/>GetDashboardSummary • SaveHealthReading<br/>SaveReminder • EvaluateHealthStatus"]
        RepoIF["Repository Interfaces<br/>HealthReading • Reminder • Activity • UserPreferences"]
    end

    subgraph Data["Data & Core Infrastructure"]
        RepoImpl["Repository Implementations & Mappers"]
        RoomDB["Room Database (caretrack.db)<br/>HealthReadingDao • ReminderDao • ActivityRecordDao"]
        DS["Preferences DataStore<br/>Profile • ThemeMode • NotificationPrefs"]
        ActSrc["ActivityDataSource<br/>(MockActivityDataSource -> Health Connect ready)"]
        Notif["ReminderNotificationHelper & AlarmReceiver"]
    end

    Main --> Screens
    Screens -- "UI Events" --> VMs
    VMs -- "collectAsStateWithLifecycle()" --> Screens
    VMs --> UCs
    VMs --> RepoIF
    VMs --> Notif
    UCs --> RepoIF
    RepoIF -. implemented by .-> RepoImpl
    RepoImpl --> RoomDB
    RepoImpl --> DS
    RepoImpl --> ActSrc
```

---

## 2. Unidirectional Data Flow & State Management

1. **ViewModels own screen state**: Every screen has a dedicated `@HiltViewModel` exposing a `StateFlow<UiState>` (e.g., `DashboardUiState`, `MetricDetailUiState`, `RemindersUiState`).
2. **Immutable UI state**: All UI state classes are marked `@Immutable` and use Kotlin `data class` or `sealed interface`.
3. **Lifecycle-aware collection**: Composables observe state via `collectAsStateWithLifecycle()` at the Route level and pass state values + event lambdas down to stateless screen composables.
4. **No ViewModels passed deep into trees**: Child composables receive only state fields and callbacks, making previews and UI testing straightforward.

---

## 3. Navigation Architecture

- **Top-level destinations** (`TopLevelDestination` enum): `Home`, `Metrics`, `Activity`, `Reminders`, `Profile`.
  - Bottom bar navigation uses `popUpTo(findStartDestination()) { saveState = true }`, `launchSingleTop = true`, and `restoreState = true` so each tab preserves scroll position and state.
- **Detail & modal-style routes** (`CareTrackRoutes`):
  - `metric_detail/{metricType}`: Opens the dedicated detail screen for `HEART_RATE`, `BLOOD_PRESSURE`, `OXYGEN_SATURATION`, or `WEIGHT`.
  - `reading_editor?readingId={readingId}&metricType={metricType}`: Opens `AddEditReadingScreen` in either create mode (`readingId = -1`) or edit mode.
  - The bottom navigation bar automatically hides on detail/editor routes to maximize chart and form space.

---

## 4. Database & Persistence Interactions

- **Room (`CareTrackDatabase`)**:
  - `health_readings` table: Indexed on `(metricType, timestampMillis)` and `(timestampMillis)` for fast filtered chart queries and recent reading feeds.
  - `reminders` table: Indexed on `(isCompleted, scheduledAtMillis)` to separate upcoming and completed tabs cleanly.
  - `activity_records` table: Unique index on `epochDay` to prevent duplicate daily records when syncing from `ActivityDataSource`.
  - Schema export is enabled (`app/schemas/`) via KSP (`room.schemaLocation`) so future schema changes can be validated with `Migration(oldVersion, newVersion)` classes without destructive fallbacks.
- **DataStore (`UserPreferencesDataStore`)**:
  - Stores user profile (`name`, `email`, `age`), `AppThemeMode` (`LIGHT`, `DARK`, `SYSTEM`), notification preferences, and the one-time `initial_seed_completed` flag.
- **Initial Seeding (`DatabaseSeeder`)**:
  - Runs once on `CareTrackApplication.onCreate()` using `ApplicationScope` (`Dispatchers.IO`). Once `initial_seed_completed` is persisted in DataStore, user deletions (e.g., clearing readings to inspect empty states) are respected across app restarts.

---

## 5. Dependency Injection (Hilt)

- `CareTrackApplication` is annotated with `@HiltAndroidApp`, and `MainActivity` with `@AndroidEntryPoint`.
- `DatabaseModule` provides singleton `CareTrackDatabase` and its DAOs.
- `RepositoryModule` binds domain repository interfaces, `ActivityDataSource`, and `ReminderNotifier` to their concrete implementations via `@Binds`.
- `CoroutineModule` provides `@IoDispatcher` and `@ApplicationScope` (`SupervisorJob() + Dispatchers.IO`).

---

## 6. Extending, Debugging & Safely Modifying CareTrack

### How to Add a New Feature
1. **Domain**: Add models in `domain/model/`, repository interface in `domain/repository/`, and validation/business logic in `domain/usecase/`.
2. **Data**: If persisted in Room, add an `@Entity` + `@Dao` in `core/database/`, increment `CareTrackDatabase` version and add a `Migration(v, v+1)` in `DatabaseModule`, then implement the repository in `data/repository/` and bind it in `RepositoryModule`.
3. **Feature UI**: Create `feature/<name>/` with `<Name>UiState.kt`, `<Name>ViewModel.kt`, and `<Name>Screen.kt` (splitting `<Name>Route` from stateless `<Name>Screen`).
4. **Navigation**: Add a route in `CareTrackDestination.kt` and register the composable in `CareTrackNavHost.kt`.
5. **Tests**: Add JVM unit tests in `app/src/test/.../feature/<name>/` using fakes from `testing/FakeRepositories.kt` and UI tests in `app/src/androidTest/`.

### How to Add Google Health Connect Later
- Implement `ActivityDataSource` (for example, `HealthConnectActivityDataSource`) using `androidx.health.connect:connect-client`.
- Swap the `@Binds` entry in `RepositoryModule.bindActivityDataSource` from `MockActivityDataSource` to the Health Connect implementation. No ViewModel or Compose screen changes are required.

### How to Debug Existing Functionality
- **Structured Logs**: Filter Logcat by `CareTrack/` (e.g., `CareTrack/HealthReadingRepo`, `CareTrack/RemindersViewModel`, `CareTrack/DatabaseSeeder`).
- **Database Inspection**: Open Android Studio **App Inspection -> Database Inspector** while running debug builds (`com.caretrack.app.debug`).
- **UI Semantics**: All interactive elements carry explicit `testTag` modifiers (`nav_*`, `metric_card_*`, `save_reading_button`, `add_reminder_fab`) for fast UI inspection and automated testing.

### How to Safely Modify Existing Features
- Keep domain validation inside `UseCase` classes (`SaveHealthReadingUseCase`, `SaveReminderUseCase`) rather than inside Composables.
- Run `./gradlew testDebugUnitTest` after any domain or ViewModel edit, and `./gradlew connectedDebugAndroidTest` when modifying navigation, Room queries, or Compose UI flows.
- Never remove `exportSchema = true` on `CareTrackDatabase` or add `fallbackToDestructiveMigration()` in production builds; always supply explicit `Migration` objects when altering tables.
