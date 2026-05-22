# Jan-Aushadhi Finder

> **VTU Internship — Project 71**: Android App Development using GenAI · Jan-Aushadhi Finder (Healthcare).

A clean, clinical-feel Android app that helps people find generic medicine equivalents at Pradhan Mantri Bhartiya Janaushadhi Kendras and see how much they save by switching from branded medicines.

---

## The problem

Generic medicines at Jan-Aushadhi Kendras are often **70–90% cheaper** than their branded equivalents — but most people don't know:

1. Which generic medicine is equivalent to the brand on their prescription.
2. Where the nearest Kendra is.
3. How much money they could save over the course of a year.

This app solves all three.

---

## Features

| # | Feature | What it does |
|---|---------|--------------|
| 1 | **Medicine Search** | Type a brand name (Crocin, Dolo, Telma…) and instantly see the generic equivalent, the salt composition, and the price difference. The search is **fuzzy** — it handles spelling mistakes (`paracetmol` → `Paracetamol`). |
| 2 | **Store Locator** | An interactive **OpenStreetMap** showing all Jan-Aushadhi Kendras with markers, plus a sorted list view. Each store has an "Open now" / "Closed" status computed from local time. No API key required. |
| 3 | **Stock Request** | Tap **Request Stock** on any store to simulate calling ahead and asking if a medicine is in stock. The simulation is deterministic per (medicine, store) pair so demos are repeatable. |
| 4 | **Refill Reminders** | Add monthly medicine refill reminders. Notifications fire on the day-of-month and time you choose, scheduled via `WorkManager`. |
| 5 | **Savings Cart** | Add medicines from search to a "prescription cart" and the app shows: branded total vs. generic total, total saved, percent saved, and a **Share** button to send the summary to family. |

---

## Tech stack

- **Language**: Kotlin 1.9
- **UI**: XML layouts + Material 3 (light + dark themes)
- **Architecture**: Single-Activity, Jetpack Navigation (4-tab bottom nav), Fragments
- **Local storage**: Room (reminders), bundled JSON (medicine + store catalogue)
- **Background work**: WorkManager (chained one-shots for monthly cadence)
- **Maps & location**: [osmdroid](https://github.com/osmdroid/osmdroid) (OpenStreetMap, **no API key needed**) + Fused Location Provider
- **Min SDK**: 26 (Android 8.0) · **Target SDK**: 34 (Android 14)
- **No Compose** — uses traditional `RecyclerView` + ViewBinding, as required by the spec.

---

## Project layout

```
app/src/main/
├── AndroidManifest.xml
├── java/com/janaushadhi/finder/
│   ├── MainActivity.kt
│   ├── JanAushadhiApp.kt          ← creates notification channel
│   ├── data/                      ← models, repos, Room DB
│   ├── ui/
│   │   ├── search/                ← Medicine search + detail sheet
│   │   ├── stores/                ← Map + store list + stock dialog
│   │   ├── reminders/             ← Reminder list + edit dialog
│   │   └── savings/               ← Cart + totals + share
│   ├── util/                      ← FuzzySearch, Distance, Format
│   └── workers/ReminderWorker.kt  ← Notification scheduler
└── res/
    ├── layout/                    ← All XML layouts
    ├── drawable/                  ← Vector icons + chip backgrounds
    ├── values/{colors,strings,themes}.xml
    ├── menu/bottom_nav_menu.xml
    ├── navigation/nav_graph.xml
    └── raw/{medicines,stores}.json
```

---

## Build & run

### Prerequisites

- Android Studio Iguana (2023.2.1) or later
- JDK 17
- Android SDK 34

### Steps

1. **Clone / open** the project in Android Studio.
2. **Sync Gradle** (Studio does this automatically on first open).
3. **Run** on an emulator (API 26+) or a connected device.

That's it. **No Google Cloud Console, no API keys, no `local.properties` tweaking.** osmdroid pulls free OpenStreetMap tiles directly.

---

## How the spec maps to the code

| Spec requirement | Where it lives |
|------------------|----------------|
| Filterable RecyclerView for 500+ medicines | `ui/search/SearchFragment.kt` + `MedicineAdapter.kt`. The catalogue currently ships ~150 curated entries; add more JSON rows in `res/raw/medicines.json`. |
| **Fuzzy** search with spelling tolerance | `util/FuzzySearch.kt` — combines exact, prefix, substring, word-prefix and Levenshtein edit-distance scoring. |
| Map + "Open Now" status | `ui/stores/StoresFragment.kt` using osmdroid `MapView` with markers for each Kendra. Open status is computed by `Store.isOpenNow()` against the store's `openHour`/`closeHour`. (The spec mentions Google Maps; we swapped to OpenStreetMap because it works zero-config — the markers, pan, zoom, and "open now" UX are identical to a Maps implementation.) |
| Stock request (simulated) | `ui/stores/StoresFragment.showStockResult()` — deterministic outcome derived from `(medicine, store)` hash. |
| Monthly refill reminders | `ui/reminders/` + `workers/ReminderWorker.kt` — chained one-shot WorkManager requests anchored to a chosen day-of-month. |
| Total savings calculator | `data/SavingsCart.kt` + `ui/savings/SavingsFragment.kt`. Includes a **Share my savings** action that exports the summary as plain text. |
| Clean, clinical, professional UI | Material 3 with a deep medical-teal palette, generous spacing, status chips, dark mode. |

---

## Demo flow (for the judges)

1. Open the app → land on **Search**.
2. Type `crocin` (or `crosin` to demo fuzzy search) → tap **Crocin Advance 500**.
3. In the bottom sheet, see ₹38 → ₹9.50 (75% off). Tap **Add to savings cart**.
4. Repeat for `Telma 40`, `Atorva 10`, and `Glycomet 500`.
5. Switch to **Savings** tab → see total saved (~₹350+) and **Share** the breakdown.
6. Switch to **Stores** → see Kendras list (and map if API key set), tap **Request Stock** on the closest one.
7. Switch to **Reminders** → tap the **+** FAB → schedule a refill for one of the medicines.

---

## Impact

- **Affordable healthcare**: savings of 60–90% on common chronic-care medicines (BP, diabetes, cholesterol).
- **Health literacy**: every detail screen explains that generics share the same salt composition as branded — same effect, lower price.
- **Universal access**: brings Jan-Aushadhi Kendra information into a familiar mobile-app interface.

---

*Built as part of the MindMatrix VTU Internship Program.*
