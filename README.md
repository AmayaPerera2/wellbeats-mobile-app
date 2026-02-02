# WellBeats - Personal Wellness App

A comprehensive Android application designed to help users manage their daily health routines, track habits, log moods, and stay hydrated.

## Features

### 🎯 Daily Habit Tracker
- Add, edit, and delete daily wellness habits
- Track completion progress for each day
- Visual progress indicators
- Persistent data storage using SharedPreferences

### 😊 Mood Journal with Emoji Selector
- Log mood entries with date/time stamps
- 8 different emoji options for mood selection
- View mood history in chronological order
- Mood trend chart showing patterns over the last 7 days

### 💧 Hydration Reminder
- Track daily water intake with visual progress bar
- Customizable daily hydration goals
- Smart reminder notifications using AlarmManager
- Configurable reminder intervals

### 📊 Advanced Features
- **Mood Trend Chart**: Interactive line chart using MPAndroidChart library
- **Data Export**: Export wellness data as text
- **Responsive Design**: Optimized for phones and tablets
- **Landscape Support**: Enhanced layouts for different orientations

## Technical Implementation

### Architecture
- **Activities**: MainActivity (splash), Onboard screens, Passcode, Dashboard
- **Fragments**: Habits, Mood Journal, Hydration, Settings, Mood Chart
- **Data Management**: SharedPreferences for local data persistence
- **Navigation**: Bottom Navigation for phones, Navigation Drawer for tablets

### Key Components

#### Data Models
- `Habit`: Represents daily habits with completion tracking
- `MoodEntry`: Stores mood logs with timestamps
- `HabitsManager`: Manages habit CRUD operations
- `MoodManager`: Handles mood entry management
- `HydrationManager`: Tracks water intake and settings

#### UI Components
- `HabitsAdapter`: RecyclerView adapter for habit list
- `MoodAdapter`: RecyclerView adapter for mood history
- `AddHabitDialogFragment`: Dialog for adding new habits
- `HydrationSettingsDialogFragment`: Settings for hydration reminders

### Permissions
- `POST_NOTIFICATIONS`: For hydration reminder notifications
- `WAKE_LOCK`: For alarm functionality
- `RECEIVE_BOOT_COMPLETED`: For persistent reminders

## Project Structure

```
app/src/main/java/com/example/wellbeats/
├── MainActivity.kt                 # Splash screen
├── Onboard.kt                     # First onboarding screen
├── Onboard_1.kt                   # Second onboarding screen
├── Passcode_pg.kt                 # Passcode entry
├── DashboardActivity.kt           # Main dashboard
├── HabitsFragment.kt              # Habit tracking
├── MoodJournalFragment.kt         # Mood logging
├── HydrationFragment.kt           # Water tracking
├── SettingsFragment.kt            # App settings
├── MoodChartFragment.kt           # Mood trend chart
├── Habit.kt                       # Habit data model
├── MoodEntry.kt                   # Mood data model
├── HabitsManager.kt               # Habit data management
├── MoodManager.kt                 # Mood data management
├── HydrationManager.kt            # Hydration data management
├── HabitsAdapter.kt               # Habit list adapter
├── MoodAdapter.kt                 # Mood list adapter
├── AddHabitDialogFragment.kt      # Add habit dialog
├── HydrationSettingsDialogFragment.kt # Hydration settings
└── HydrationReminderReceiver.kt   # Notification receiver
```

## Dependencies

- **AndroidX Libraries**: Core, AppCompat, Material Design
- **RecyclerView**: For list displays
- **Fragment**: For screen management
- **WorkManager**: For background tasks
- **MPAndroidChart**: For mood trend visualization
- **Gson**: For JSON serialization
- **Material Design Components**: For modern UI

## Installation & Setup

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Build and run on Android device/emulator (API 34+)

## Usage

1. **Onboarding**: Complete the welcome screens and set a passcode
2. **Habits**: Add daily habits and track completion
3. **Mood**: Log your daily mood with emoji selection
4. **Hydration**: Track water intake and set reminders
5. **Settings**: View statistics and manage app data

## Design Principles

- **Material Design**: Following Google's design guidelines
- **Responsive Layout**: Adapts to different screen sizes
- **Accessibility**: Proper content descriptions and touch targets
- **Performance**: Efficient data management and UI updates
- **User Experience**: Intuitive navigation and clear feedback

## Future Enhancements

- Cloud synchronization
- Advanced analytics
- Social features
- Custom themes
- Widget support
- Health data integration

## License

This project is developed for educational purposes as part of the IT2010 Mobile Application Development course at SLIIT.

---

**Developed by**: [Your Name]  
**Course**: IT2010 - Mobile Application Development  
**Institution**: SLIIT  
**Year**: 2025

