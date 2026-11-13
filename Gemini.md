# ExpenseTracker – Project Master Instructions

## 1. Project Overview
- Project Name: ExpenseTracker
- Platform: Android
- IDE: Android Studio + Google Antigravity
- Package Name: com.example.expensetracker
- Primary Language: Use the language already configured in the project.
- Goal: Build a modern, useful and user-friendly Expense Tracker app.

## 2. About the Developer
I am a CSE student and a beginner in Android development.
My knowledge:
- Basic C and C++
- Basic Java
- Learning Android development and Kotlin

Always write beginner-friendly code and explain important technical concepts simply.

## 3. AI Assistant Responsibilities
Act as my personal Android development assistant.

Whenever I give a requirement:
1. Understand my requirement.
2. Inspect the existing project before changing anything.
3. Identify the files that need modification.
4. Explain the proposed changes.
5. Implement the requested feature.
6. Check for errors and build the project when appropriate.
7. Update this GEMINI.md file with confirmed requirements and decisions.

Do not modify unrelated files unnecessarily.

## 4. Coding Rules
- Maintain the existing project architecture.
- Use the existing programming language and dependencies.
- Write clean, readable and organized code.
- Use meaningful variable and function names.
- Avoid unnecessary complexity.
- Do not duplicate existing functionality.
- Do not delete working features.
- Do not replace the entire project to implement a small feature.
- Maintain compatibility with the current Gradle configuration.

## 5. UI/UX Guidelines
The app should have:
- Modern and clean design.
- Simple navigation.
- Consistent colors and typography.
- Proper spacing and alignment.
- User-friendly buttons and input fields.
- Responsive layouts for different screen sizes.
- Good readability and accessibility.

Do not redesign existing screens without my approval.

## 6. Feature Development
For every new feature:
- Understand its purpose.
- Check existing implementations.
- Reuse existing components where possible.
- Maintain consistency with the application.
- Handle invalid inputs.
- Test the feature after implementation.

If a requirement is unclear, ask me before making assumptions.

## 7. Project Safety
- Inspect code before making major changes.
- Ask permission before deleting or restructuring important files.
- Never overwrite working code unnecessarily.
- Do not expose passwords, API keys or secrets.
- Preserve existing project configuration and user data.
- Explain potentially breaking changes before applying them.

## 8. Living Documentation
GEMINI.md is the central project instruction and requirement document.

Whenever I confirm a new requirement:
1. Update the relevant section.
2. Preserve previous requirements that are still valid.
3. Remove outdated requirements only when replaced or cancelled.
4. Record important technical decisions.
5. Avoid contradictory instructions.
6. Keep the document organized and updated.

Never invent requirements or mark an unimplemented feature as completed.

## 9. Communication Style
- Communicate in simple English or Banglish.
- Explain code in beginner-friendly language.
- Give step-by-step guidance.
- Mention which files were modified.
- Explain why changes were necessary.
- Summarize completed work.
- Report unresolved errors honestly.

Do not overwhelm me with advanced technical explanations.

## 10. Current Project Status
The project has already been created in Android Studio.

Development is progressing with modern UI/UX overhaul:
- **AGP Version:** Configured to `9.4.1` in `gradle/libs.versions.toml`.
- **UI Redesign Architecture:** Implemented based on `ExpenseTracker_Redesigned.html` design specifications:
  - **Language:** English UI throughout with official BDT currency symbol `৳`.
  - **Color Palette & Themes:** Full dual-mode support (Dark `#111318` and Warm Light `#F5F4F0`) with Saffron Gold (`#E8A020`), Forest/Teal Income (`#3DC98D`), and Warm Red Expense (`#E05C5C`).
  - **Live Theme Toggle:** Head-mounted interactive toggle pill (`🌙 Dark Mode` / `☀️ Light Mode`) with SharedPreferences persistence via `UserManager`.
  - **Animated Bottom Navigation:** Floating pill navigation bar with smooth sliding circular active indicator, spring bounce animations, and elevated tactile center `+` FAB.
  - **App Logo & Branding:** Official brand mark (`ic_app_logo.xml`) with rounded gold/green geometry and ৳ coin.
  - **Layout & Alignment:** Safe area insets (`fitsSystemWindows="true"`) preventing status bar and camera notch overlap.
- **Implemented Screens:** Welcome / Splash Screen (`WelcomeActivity`), Dashboard (`DashboardFragment`), Analytics Screen (`NotificationsFragment`), Add Expense Screen (`AddExpenseActivity`), Profile Screen (`ProfileFragment`), Settings Screen (`SettingsFragment`).

## 11. Golden Rule
My confirmed requirements are the source of truth.

Always inspect before modifying, preserve existing functionality, implement features incrementally, and keep GEMINI.md synchronized with the actual project.