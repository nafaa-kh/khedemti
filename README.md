# Khedemti (خدمتي) — Android App for Service Workers & Artisans

**Khedemti** is a native Android application built with **Kotlin, Jetpack Compose, Material 3, and Room SQLite**, designed for independent service workers and tradespeople (plumbers, painters, home decorators, electricians, masons, and multi-service artisans).

## Key Features

- **Trilingual & RTL Support**: Instant switching between **French (`Français`)**, **Arabic (`العربية` with full RTL layout)**, and **English** with configurable currency (default `DA` / DZD).
- **Relational SQLite Database (Room)**:
  - **Company Profile**: Business name, owner/artisan details, trade type, NIF/RC tax ID, currency, default tax %, default hourly labor rate, and default quote/invoice notes.
  - **Vendors (Fournisseurs)**: Supplier contact details, categories, and notes.
  - **Customers (Clients)**: Customer directory with phone, address, city, and job notes.
  - **Products & Material Purchases**: Product catalog supporting **Measurement / Product Types** — `Unit` (`pcs`), `Area / Surface` (`m²` for Placo BA13, walls to paint, tiling with built-in **Length × Width** calculator), `Length` (`m` for plumbing installations & piping), `Volume` (`L`), `Weight` (`kg`), and `Package` — with purchase price, selling price, live unit profit & margin %, stock levels, and a **Purchase Log**.
- **Quotes (`Devis`) & Cost Calculation**:
  - Itemized builder combining products from catalog or custom service lines (including **L × W** area & linear length calculators), labor hours × hourly rate, extra expenses, discounts, and optional tax (TVA).
  - Real-time internal cost vs. customer quote total and **estimated net profit & margin %**.
  - **1-tap conversion** from Devis to Invoice.
  - Native **PDF export & sharing** via Android `PdfDocument` + `FileProvider` (showing saved dimensions like `4.5×3.2m`).
- **Invoice & Payment Manager**:
  - Track `Unpaid`, `Partial`, `Paid`, and `Overdue` invoices with payment progress bars.
  - Record full or partial payments (Cash, CCP / BaridiMob, Bank Transfer, Check, Card) with automatic invoice balance and status updates.
  - Native **Invoice PDF export & sharing**.
- **Weekly Calendar & Task Planner**:
  - Visual 7-day weekly strip with workload indicators and color-coded job cards.
  - Fast **1-tap Replanning** (`+1 day`, `+2 days`, `+7 days`, or custom date & hour) and status tracking (`Planned`, `In Progress`, `Completed`, `Postponed`).
- **Financial & Work Reports**:
  - Period filters (`Week`, `Month`, `Year`, `All`).
  - Revenue vs. Costs vs. Benefits bar chart, Costs breakdown, Payment states breakdown, Work/Task overview, and per-job profitability list.
- **Local & Google Drive Backup with Automatic Scheduling (Planification)**:
  - Full 11-table JSON backup & restore locally and directly to/from **Google Drive** via Android Storage Access Framework (`CreateDocument` / `OpenDocument`) and direct Drive sharing.
  - Automatic scheduled backups (`Daily`, `Weekly`, `Monthly`) via Android **WorkManager**, with optional auto-sync to a user-selected persistent folder.
- **Optional Login & Forgot-Password Security Recovery**:
  - Optional login screen protected with salted **PBKDF2-HMAC-SHA256** password hashing and brute-force lockout protection.
  - Dual offline-capable password recovery: **2 Security Questions** + a one-time **Backup Recovery Key** (`KHD-XXXX-XXXX-XXXX`).

## Build & Test

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug
```

The generated APK is located at `app/build/outputs/apk/debug/app-debug.apk`.
