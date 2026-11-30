# Daily Hishab — ডেইলি হিসাব

A simple, fast salary & expense tracker built for Bangladesh.

## Features

- Add your monthly salary/earnings as **income**, or any expense — each tagged to
  **Cash**, **bKash**, or **Bank**.
- Day-by-day expenses with friendly categories (Food, Transport, Bills, Shopping,
  Rent, Medical, Education, Others).
- Amounts shown in **৳ with Bangla numerals** (৳১,২৩,৪৫৬) and South-Asian grouping.
- **Home** tab: this month's income, expense, net balance, per-account summary and
  recent transactions.
- **History** tab: every month you've recorded; tap any month for its summary.
- **Monthly summary**: category breakdown with share bars, per-account breakdown,
  full transaction list, and **Export to PDF** (share to WhatsApp/e-mail/save).

## Tech

- Kotlin, Material 3 (XML views), ViewBinding — lean, snappy, no heavy frameworks.
- Local SQLite storage (works fully offline, nothing leaves your phone).
- PDF export uses Android's built-in PdfDocument; amounts appear as `Tk 1,234.00`
  there because PDF fonts don't include Bengali glyphs.
- minSdk 24 (Android 7.0), targetSdk 33.

## Build the APK

### Option A — Android Studio (recommended)

1. Open Android Studio → **File > Open** → select this `daily hishab` folder.
2. If Studio reports a missing `gradle-wrapper.jar`, use the one-click quick-fix
   shown in the event log ("Add Gradle wrapper JARs") — it reads
   `gradle/wrapper/gradle-wrapper.properties` (Gradle 7.6.4) and downloads it.
3. Once synced: **Build > Build App Bundle(s)/APK(s) > Build APK(s)**.
4. The APK appears in `app/build/outputs/apk/debug/app-debug.apk`.
   Copy it to your phone and install.

### Option B — GitHub Actions (no Android Studio needed)

1. Create a GitHub repository and push this folder to it
   (a `.github/workflows/build-apk.yml` is included).
2. The workflow runs automatically and produces a downloadable APK artifact
   under the run's **Artifacts** section.

## Project layout

```
app/src/main/java/com/dailyhishab/app/
  MainActivity.kt        — bottom navigation shell
  HomeFragment.kt        — dashboard (month totals, accounts, recent list)
  HistoryFragment.kt     — list of all months
  SummaryActivity.kt     — month summary + PDF export
  AddTransactionSheet.kt — add/edit income or expense (bottom sheet)
  TransactionAdapter.kt  — transaction row list
  MonthAdapter.kt        — month card list
  PdfExporter.kt         — PDF report generation
  Db.kt                  — SQLite schema + queries
  Models.kt / Money.kt / Dates.kt — data + formatting helpers
```
