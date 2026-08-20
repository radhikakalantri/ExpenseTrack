# Expense Tracker (Android · Kotlin · Jetpack Compose)

A money-tracker style Android app built with **Clean Architecture**, **MVVM**,
**Jetpack Compose**, **Room**, **SharedPreferences**, **Hilt**, and a
phone + OTP login flow with per-user data isolation.

## Features

- **Phone number + OTP login** — enter a phone number, get a 6-digit code, verify, and you're in. Each phone number is its own account with its own transactions (Room-enforced via a `userId` foreign key + cascading delete).
- **Logout** — from the dashboard or Settings, with a confirmation dialog. Clears the session but keeps your data for next time you log back in.
- Add / edit / delete income & expense transactions, each with an explicit **type** field (Expense or Income)
- 21 default categories (Food, Groceries, Transport, Fuel, Shopping, Rent, Bills, Entertainment, Health, Education, Travel, Personal Care, Subscriptions, Insurance, Salary, Business, Freelance, Investments, Gifts, Refunds, Other) with matching icons and colors
- **Bold, colorful dashboard** with a gradient hero card (balance, income/expense pills, month navigation) and a big donut chart of category spending right below it
- **Profile page** — gradient avatar (auto-generated from your name's first letter), editable display name, phone number, "member since" date, and gradient stat cards (transaction count, total spent, total income). Reachable by tapping the avatar on the dashboard or "View profile" in Settings.
- Consistent, polished form UI across the app — a shared `GradientButton` (pill-shaped, gradient-filled) for primary actions and `AppTextField` (rounded, softly-tinted) for all text inputs, instead of default Material components
- **Filter & sort bottom sheet** — filter by type/category, sort by date or amount, with a badge indicator when active
- **Statistics screen with Daily / Weekly / Monthly / Yearly tabs**, each with its own date-range navigation and category breakdown
- **Share an expense via Bluetooth** (or any other app) — pulls up Android's system share sheet so the user picks Bluetooth, WhatsApp, Messages, etc.
- Settings: currency symbol, light/dark/system theme, monthly budget — persisted via **SharedPreferences**
- Data persisted locally with **Room**, scoped per logged-in user

## Architecture

```
com.example.expensetracker
├── data/
│   ├── auth/                   # SessionManager (SharedPreferences), AuthRepositoryImpl (demo OTP)
│   ├── local/                  # Room database, DAOs, entities (Expense, Category, User)
│   ├── mapper/                  # Entity <-> Domain model mappers
│   ├── preferences/              # SharedPreferences wrapper (PreferencesManager)
│   └── repository/               # Repository implementations
├── domain/
│   ├── model/                   # Expense, Category, User, ExpenseFilter, StatsPeriod, PeriodCalculator, ...
│   ├── repository/               # Repository interfaces (ExpenseRepository, AuthRepository, ...)
│   └── usecase/                  # Business logic, incl. ApplyExpenseFilterUseCase (unit tested)
├── di/                       # Hilt modules
└── presentation/
    ├── screens/                  # auth, home, addedit, stats, settings
    ├── components/                 # FilterSortBottomSheet, CategoryPieChart, BalanceSummaryCard, ...
    ├── navigation/                  # NavHost, gated on login state
    ├── theme/                      # Material3 theme
    └── util/                       # Formatting, icon mapping, ShareUtils (Bluetooth/system share)
```

Dependency direction always points inward: **presentation → domain ← data**.
The domain layer has zero Android/Room/Compose imports, so business logic is
fully unit-testable in plain JVM tests (see `app/src/test/`).

## ⚠️ Two things worth understanding before shipping

1. **OTP delivery now goes through Firebase Phone Auth** (`FirebaseAuthRepositoryImpl`) instead of the local demo generator. **You must configure a Firebase project before the app will build or run** — see "Firebase setup" below. A `DemoAuthRepositoryImpl` (no backend required, OTP shown on-screen) is still in the codebase as a reference/fallback if you want to run the app without setting up Firebase — see "Switching back to demo auth" below.

2. **"Bluetooth sharing" uses Android's system share sheet**, not raw
   Bluetooth sockets/GATT. `ShareUtils.shareExpense()` fires a standard
   `ACTION_SEND` intent; the user picks "Bluetooth" (or WhatsApp, Messages,
   etc.) from the chooser dialog, and the OS's own Bluetooth-share handler
   takes it from there. This is the same mechanism virtually every Android
   app uses to "send via Bluetooth" — there's no public API to push a file
   over Bluetooth without going through this flow (or building a full
   pairing/discovery UI with runtime permissions, which would need real
   hardware to ever test properly).

## Firebase setup (required to build)

The app won't compile until `app/google-services.json` exists — see
`app/google-services.json.PLACEHOLDER-READ-ME.txt` for the exact steps, summarized here:

1. Create a project at https://console.firebase.google.com and add an Android app with package name `com.example.expensetracker`.
2. Download the generated `google-services.json` and place it at `app/google-services.json` (replacing the placeholder text file).
3. In the Firebase Console: **Authentication → Sign-in method → enable Phone**.
4. Run `./gradlew signingReport` and add the printed **debug SHA-1** (and SHA-256) to the Firebase project's app settings — this lets Play Integrity silently verify the app instead of falling back to a visible reCAPTCHA challenge.
5. *(Recommended for development)* In **Authentication → Sign-in method → Phone → "Phone numbers for testing"**, add a test number with a fixed code (e.g. `+15555550100` / `123456`) so you can log in on an emulator without a real SIM or SMS delivery.

### Why `sendOtp` takes an `activityProvider` lambda

Firebase's `PhoneAuthProvider.verifyPhoneNumber(...)` **requires a live `Activity`** to attach its invisible reCAPTCHA/Play Integrity check — that's a hard constraint of Firebase's API, not a design choice made here. Rather than importing `android.app.Activity` directly into the domain-layer `AuthRepository` interface (which would break the "domain has zero Android imports" rule the rest of this project follows), `sendOtp` accepts a `() -> Any?` lambda that the data layer casts back to `Activity`. This is a documented, deliberate compromise — flagged with a comment right on the interface — rather than something papered over. A backend that doesn't need an Activity (Twilio, a custom REST API) can simply ignore the lambda.

### Switching back to demo auth (no Firebase required)

If you want to run/demo the app without setting up a Firebase project, open `di/RepositoryModule.kt` and change:
```kotlin
abstract fun bindAuthRepository(impl: FirebaseAuthRepositoryImpl): AuthRepository
```
to:
```kotlin
abstract fun bindAuthRepository(impl: DemoAuthRepositoryImpl): AuthRepository
```
You can also then remove the `com.google.gms.google-services` plugin and Firebase dependencies from the Gradle files, and delete `google-services.json`, if you don't want the Firebase SDK in the build at all.

## Getting started

1. Complete the **Firebase setup** steps above first — the app will not build without `app/google-services.json`.
2. **Open in Android Studio** (Koala/2024.1+) → `File > Open` → select the `ExpenseTracker` folder.
3. Let Gradle sync.
4. Run on an emulator or device with **minSdk 26 (Android 8.0)+**.
5. On first launch you'll land on the phone-entry screen. Enter a phone number (a Firebase test number if you configured one, or a real number if not), tap **Send OTP**, and enter the code you receive by SMS (or the fixed test code, if using a test number).

## Running the tests

```
./gradlew test
```

Test coverage (`app/src/test/`, all pure JVM — no emulator needed):
- `PeriodCalculatorTest` — date-range math for daily/weekly/monthly/yearly stats
- `PhoneNumberValidatorTest` — phone number format validation
- `ApplyExpenseFilterUseCaseTest` — filter + sort logic used by the home screen
- `AuthUseCasesTest` — OTP request/verify flow, using `FakeAuthRepository`
- `AddExpenseUseCaseTest` — amount validation and per-user data isolation, using `FakeExpenseRepository`

## Notable implementation details

- **Per-user data isolation**: every `ExpenseEntity` row has a `userId` foreign key (`CASCADE` delete), and every repository/use-case method takes a `userId` parameter. Nothing in the UI can accidentally query another user's data.
- **Room relation query**: `ExpenseWithCategory` uses `@Embedded` + `@Relation` so a single query returns expenses joined with their category, avoiding N+1 queries.
- **Session persistence**: `SessionManager` stores the logged-in user's row id in SharedPreferences; `MainActivity` waits for `isSessionResolved` before deciding whether to show the login screen or the dashboard, avoiding a flash of the wrong screen on cold start.
- **Custom donut chart**: `CategoryPieChart` is drawn with `Canvas` + `drawArc`, no third-party charting library.
- **Filter & sort**: staged locally in `FilterSortBottomSheet` and only committed to the ViewModel on "Apply".
- **Daily/Weekly/Monthly/Yearly stats**: `PeriodCalculator` (pure domain logic) turns a `StatsPeriod` + reference date into a date range, label, and prev/next step — fully unit tested.
- **Default categories & Room migration**: seeded via `CategoryRepository.ensureDefaultCategories()` on first launch; the DB uses `fallbackToDestructiveMigration()` since there are no production installs yet — replace with a real `Migration` before shipping if the schema needs to change under real users.

## Extending it

- Swap `AuthRepositoryImpl` for Firebase Phone Auth or Twilio Verify to get real SMS delivery.
- Add recurring transactions: extend `ExpenseEntity` with a `recurrenceRule` column + a `WorkManager` job.
- Add cloud sync: implement a `RemoteExpenseDataSource` and merge it behind the existing `ExpenseRepository` interface.
- Add CSV export: a new use case reading from `ExpenseRepository` and writing to `MediaStore`.
