# Smart Expense & Loan Manager

Native Android personal finance, loan, EMI, payment, reminder, and monthly budget management application built in **100% Java 17** with **Material Design 3**, **Room (offline-first)**, **Cloud Firestore**, **Firebase Authentication (Credential Manager)**, **WorkManager**, **AlarmManager**, and **MPAndroidChart**.

## Implemented Phases (Phases 1–8 Complete)

- **Phase 1 — Foundation & Authentication:** Gradle configuration (AGP 8.7.3, compileSdk 35, minSdk 26, Java 17), Material 3 Light & Dark themes, Firebase Auth with Android Credential Manager (`GetGoogleIdOption`), `SplashActivity`, `LoginActivity`, `ProfileSetupActivity` (including logout and reauthenticated cascade account deletion), `MainActivity` (5-tab navigation + Quick Actions), `SettingsFragment`, Room v1–v5 schema, `CurrencyUtils` (paise `long` + `BigDecimal`), `DateUtils`, `AppExecutors`, and `Resource<T>`.
- **Phase 2 — Loan Management:** Support for all 7 loan categories (Credit Card, Credit Card Jumbo Loan Mode A Custom & Mode B Fixed EMI, Insurance Policy Loan, Personal Loan, Home Loan, Vehicle Loan, Custom Loan), `LoanListFragment` with search and type/status filters, `AddEditLoanActivity`, `LoanDetailsActivity` with audited safe closure, and security guardrails (last 4 digits only; never stores full card numbers/CVV/PIN).
- **Phase 3 — EMI Schedule & Payments:** `InterestCalculator` & `EmiCalculator` (reducing-balance, flat, zero-interest, policy interest-only, leap-year/month-end `LocalDate` anchoring, Fees → Interest → Principal allocation), `EmiScheduleActivity`, `RecordPaymentActivity` (idempotent recording, partial/extra payments, `User-Recorded` labeling), atomic Firestore payment & reversal transactions with append-only `auditEvents`, `PaymentHistoryActivity`, `PaymentDetailsActivity`, `PdfReceiptGenerator` (with mandatory disclaimer), and `ReceiptPreviewActivity` (`PdfRenderer` + `FileProvider`).
- **Phase 4 — Notifications & Reminders:** `ReminderScheduler` (AlarmManager exact alarms + WorkManager fallback `ReminderFallbackWorker`), `NotificationHelper` (3 channels: EMI reminders, budget alerts, sync alerts), `ReminderReceiver`, `BootReceiver` (boot, package replace, timezone/date/time change), `RescheduleRemindersWorker`, and `ReminderSettingsActivity`.
- **Phase 5 — Income, Expenses & Monthly Budgets:** `TransactionsFragment` (Income/Expense tabs), `AddEditIncomeActivity`, `AddEditExpenseActivity`, `MonthlyBudgetActivity`, `BudgetCalculator` (excludes `EMI` category from ordinary consumption budget by default; 50% / 75% / 90% / 100% threshold alerts).
- **Phase 6 — Advanced Financial Features:** `DebtPlanner` & `DebtPlannerActivity` (Normal vs. Avalanche vs. Snowball read-only simulations), `PrepaymentCalculator` & `PrepaymentCalculatorActivity` (lump-sum + extra monthly, reduce tenure vs. reduce EMI), and `FinancialCalendarActivity` (color-coded Green/Orange/Red/Grey monthly calendar grid with day detail sheet).
- **Phase 7 — Dashboard, Reports, Exports & Offline Sync:** `DashboardFragment` (KPIs + MPAndroidChart `BarChart` & `PieChart` + quick shortcuts), `ReportsFragment` (10 report types, 6 date presets, PDF/CSV export & share via `ReportGenerator`), `SyncWorker` (periodic `NetworkType.CONNECTED` Room `sync_outbox` processor with retry cap), and `AboutActivity`.
- **Phase 8 — Testing, Security Rules Verification & Packaging:** JUnit unit tests (`CurrencyUtilsTest`, `LoanModelTest`, `EmiCalculatorTest`, `ReminderScheduleLogicTest`, `BudgetCalculatorTest`, `DebtPlannerTest`, `PrepaymentCalculatorTest`), Android instrumented tests (`RoomDatabaseIntegrationTest`, `SyncWorkerIntegrationTest`), and Firebase Emulator Firestore Security Rules test suite (`firebase/rules-test/`).

## Prerequisites & Firebase Setup

1. Create a Firebase project in the [Firebase Console](https://console.firebase.google.com/).
2. Enable **Authentication → Google** sign-in provider and copy the **Web Client ID** into `app/src/main/res/values/strings.xml` (`default_web_client_id`).
3. Register an Android app with package name `com.smartfinance` (add your debug & release SHA-1 fingerprints), download `google-services.json`, and place it at `app/google-services.json` (see `app/google-services.json.template`).
4. Enable **Cloud Firestore** and deploy the security rules and composite indexes:
   ```bash
   firebase deploy --only firestore:rules,firestore:indexes
   ```

## Build & Test Commands (Android Studio / Local Machine)

Run Unit Tests:
```bash
./gradlew testDebugUnitTest
```

Run Instrumented Tests (with an emulator or Android device connected):
```bash
./gradlew connectedDebugAndroidTest
```

Run Firestore Security Rules Tests (requires Node.js & Firebase CLI):
```bash
cd firebase/rules-test
npm install
npm test
```

Build Debug APK:
```bash
./gradlew assembleDebug
```

Build Release App Bundle (configure signing config in `app/build.gradle` first):
```bash
./gradlew bundleRelease
```
