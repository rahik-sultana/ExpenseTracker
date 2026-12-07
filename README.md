# ExpenseTracker

A modern Android personal expense & income tracker built with Kotlin, SQLite, and Firebase, featuring an **Obsidian & Fresh Lime** dual-theme UI and BDT (`৳`) currency support.

## Features

- **Dashboard (`DashboardFragment`):**
  - Live monthly balance card with clickable **Income** and **Expenses** chips that open `AddExpenseActivity` pre-selected.
  - 7-day weekly spending bar chart, quick action tiles (`Add ৳`, `History`, `Budget`, `AI Insight`), and recent transactions list.
  - Instant Light / Dark theme toggle.
- **Add Transaction (`AddExpenseActivity`):**
  - Supports **Expense**, **Income**, and **Transfer** types, 8 categories (`Food`, `Transport`, `Shopping`, `Bills`, `Leisure`, `Education`, `Health`, `Other`), date picker, and optional notes.
- **History (`HistoryFragment`):**
  - Searchable, filterable (`All`, `Expense`, `Income`) transaction list with styled delete confirmation and **Undo** snackbar.
- **Analytics (`NotificationsFragment` & `DonutChartView`):**
  - Interactive `DonutChartView` with rounded capsule arcs, sweep animation, and tap-to-inspect category breakdown across **Week**, **Month**, and **Year** periods.
  - Key Metrics strip (`Daily avg`, `Top spend`, `Budget left`).
- **Profile & Settings (`ProfileFragment`):**
  - Inline display name editing, profile photo bottom sheet (Camera / Gallery / Remove), Quick Stats (`Entries`, `Budget used`, `Net balance`).
  - Google Sign-In & Cloud Firestore sync (`AuthManager`, `CloudSyncManager`) plus Guest / Offline mode.
  - Dark mode switch, Monthly budget editor with preset chips, Daily reminder toggle (`8:30 PM`), and Reset All Data confirmation.
- **Popups, Banners & Notifications:**
  - `28dp` rounded Material dialogs (`AppDialogs`), bottom-nav-anchored Snackbars (`AppFeedback`), top slide-down In-App Banners (`MainActivity`), and system notification channels (`budget_alerts` at 80%+ spend and `reminders` via `NotificationHelper` & `ReminderReceiver`).

## Tech Stack

- **Language:** Kotlin
- **UI:** Android Views, Material Components, Edge-to-Edge (`enableEdgeToEdge()`), custom `CurvedBottomNavView` & `DonutChartView`
- **Local Storage:** SQLite (`ExpenseDatabase`, `TransactionRepository`) + `SharedPreferences` (`UserManager`)
- **Cloud & Auth:** Firebase Authentication (Google Sign-In) & Cloud Firestore

## Getting Started (Collaborators)

1. Clone the repository and switch to a new branch from `main`:
   ```bash
   git clone https://github.com/shaddhow/ExpenseTracker.git
   cd ExpenseTracker
   git checkout -b your-feature-branch
   ```
2. Open the project in Android Studio and sync Gradle.
3. Build and run on an emulator or Android device (`minSdk 24`).
   > Note: Guest mode works completely offline. For Google Sign-In on a new machine, register your debug SHA-1 in the Firebase Console.
4. Push your branch and open a Pull Request to `main`.
