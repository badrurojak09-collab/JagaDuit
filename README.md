# JagaDuit — Fase 0.2

Pencatat uang anti impulsif untuk Android. Fase ini berisi pencatatan cepat,
angka aman hari ini, uang masuk yang tidak tetap, dan hutang dengan angsuran.
Kunci budget (Accessibility) belum ada.

## Isi
- Kotlin + Jetpack Compose (Material 3), satu modul.
- Room: tabel `transactions`, `categories`, `budgets`, `incomes`, `debts`.
- DataStore: `fixed_bills_left` (tagihan wajib belum dibayar).
- Rumus angka aman di `domain/SafeToSpendCalculator.kt`:

```
funds     = uang masuk bulan ini; kalau kosong, pakai budget
remaining = max(funds - spent, 0)
usable    = max(remaining - fixedBills - debtDue, 0)
perDay    = usable / max(daysLeft, 1)
```

- Angsuran hutang di `domain/DebtCalculator.kt`:

```
monthsLeft      = bulan sampai tenggat, termasuk bulan ini
monthlyRequired = ceil(sisa / monthsLeft)
```

## Memakai
- **Hari ini**: catat pengeluaran, tekan "+ Catat uang masuk" untuk gaji/bonus,
tekan "Atur budget" untuk budget cadangan dan tagihan wajib.
- **Hutang** (tab bawah): tambah hutang dengan sisa dan jumlah bulan sampai lunas,
lalu tekan "Bayar" tiap kali membayar angsuran.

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
├─ domain/                 Period, SafeToSpendCalculator, DebtCalculator
├─ ui/today/               TodayScreen, TodayViewModel
├─ ui/debt/                DebtScreen, DebtViewModel
├─ ui/theme/
└─ util/Money.kt           format dan parse rupiah
```

## Belum dikerjakan (fase berikutnya)
- Budget per kategori dan kunci kategori.
- Wishlist dengan jeda 24 jam.
- Blokir aplikasi belanja (AccessibilityService + overlay).
- Auto-catat dari notifikasi bank.
