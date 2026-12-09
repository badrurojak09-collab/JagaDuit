# JagaDuit — Fase 0

Pencatat uang anti impulsif untuk Android. Fase 0 berisi pencatatan cepat dan
angka aman hari ini. Kunci budget (Accessibility) belum ada.

## Isi
- Kotlin + Jetpack Compose (Material 3), satu modul.
- Room: tabel `transactions`, `categories`, `budgets`.
- DataStore: `fixed_bills_left` (tagihan wajib belum dibayar).
- Rumus angka aman di `domain/SafeToSpendCalculator.kt`:

```
remaining = max(budget - spent, 0)
usable    = max(remaining - fixedBills, 0)
perDay    = usable / max(daysLeft, 1)
```

- Uang disimpan sebagai `Long` rupiah utuh. Tidak pakai `Double`.

## Build
```
./gradlew assembleDebug
./gradlew test
```

## Struktur
```
app/src/main/java/com/jagaduit/app/
├─ JagaDuitApp.kt          Application, dependency sederhana
├─ MainActivity.kt
├─ data/                   Entity, DAO, database, repository, DataStore
├─ domain/                 Period, SafeToSpendCalculator
├─ ui/today/               TodayScreen, TodayViewModel
├─ ui/theme/
└─ util/Money.kt           format dan parse rupiah
```

## Belum dikerjakan (fase berikutnya)
- Budget per kategori dan kunci kategori.
- Wishlist dengan jeda 24 jam.
- Blokir aplikasi belanja (AccessibilityService + overlay).
- Auto-catat dari notifikasi bank.
