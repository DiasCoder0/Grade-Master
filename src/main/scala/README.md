# Struktur Kode GradeMaster

Proyek ini menggunakan pola **Model-View-Controller (MVC)** untuk memisahkan tanggung jawab dan meningkatkan maintainability.

## 📁 Struktur Folder

```
src/main/scala/
├── model/           # Data models dan business logic
│   ├── Model.scala         # Domain types: Grade, SampleStatus, BatchSample, dll
│   ├── AppState.scala      # State global aplikasi
│   └── AuthState.scala     # State autentikasi pengguna
│
├── view/            # Komponen UI dan halaman
│   ├── Components.scala         # Komponen UI reusable
│   ├── PageDashboard.scala      # Halaman dashboard utama
│   ├── PageSampelBaru.scala     # Form pencatatan sampel baru
│   ├── PageCacat.scala          # Identifikasi cacat fisik
│   ├── PageCupping.scala        # Penilaian cupping
│   ├── PageLaporan.scala        # Laporan grade final
│   └── PageLogin.scala          # Halaman login
│
└── controller/      # Logika aplikasi dan routing
    ├── App.scala         # Root renderer dan router
    └── Main.scala        # Entry point aplikasi
```

## 🏗️ Deskripsi Komponen

### Model (Business Logic & Data)

**Model.scala**
- Definisi tipe data domain: `Grade`, `SampleStatus`, `BatchSample`, `DefectEntry`, `CuppingAttribute`
- Pure functions untuk kalkulasi: `ScoreCalc` object dengan fungsi-fungsi matematis
- Companion objects: `Grade` dan `SampleStatus` dengan utility functions

**AppState.scala**
- State global untuk navigasi (`currentPage`, `selectedBatchId`)
- Filter dan search state
- Data cacat (fullDefects, partialDefects)
- Atribut cupping (cuppingAttrs)
- Flavor notes dan cupping notes

**AuthState.scala**
- State autentikasi (`isLoggedIn`, `currentUser`)
- User profiles dan credentials
- Fungsi login/logout

### View (User Interface)

**Components.scala**
- Komponen UI reusable: `sidebar`, `pageHeader`, `searchBar`, `gradeBadge`, `statusBadge`
- Helper functions untuk membuat elemen DOM
- SVG icons

**Page*.scala**
- Masing-masing file merender satu halaman lengkap
- Menggunakan Components untuk konsistensi UI
- Membaca dari AppState/AuthState, tidak menyimpan logic bisnis

### Controller (Application Logic)

**Main.scala**
- Entry point: dipanggil saat browser load `main.js`
- Menunggu DOM ready sebelum mount aplikasi

**App.scala**
- Root renderer dan router
- Menentukan halaman aktif berdasarkan `AppState.currentPage`
- Handle mounting/unmounting halaman
- Navigasi antar halaman

## 🔄 Alur Data

1. **User Input** → View menangkap event (click, input, dll)
2. **View** → Update state di Model (AppState/AuthState)
3. **Model** → State berubah
4. **Controller** → Detect perubahan, trigger re-render
5. **View** → Render ulang dengan data baru dari Model

## 📝 Convention

- **Package declarations**: Semua file memiliki package declaration yang sesuai
  - `package model` untuk model files
  - `package view` untuk view files
  - `package controller` untuk controller files

- **Imports**: 
  - View files import: `model.*`, `view.Components.*`
  - Controller files import: `model.*`, `view.*`

- **Naming**:
  - Model files: data types dan state objects
  - View files: `Page*.scala` untuk halaman, `Components.scala` untuk reusable UI
  - Controller files: `App` untuk router, `Main` untuk entry point

## 🎯 Keuntungan Struktur MVC

1. **Separation of Concerns**: Logic bisnis, UI, dan aplikasi flow terpisah
2. **Reusability**: Components bisa dipakai di banyak halaman
3. **Testability**: Model dan logic bisa ditest tanpa UI
4. **Maintainability**: Mudah menemukan dan mengubah kode
5. **Scalability**: Mudah menambah halaman atau fitur baru

## 🔧 Build & Run

```bash
# Compile Scala.js ke JavaScript
sbt fastLinkJS

# Production build (optimized)
sbt fullLinkJS
```

Output: `target/scala-3.3.3/grademaster-fastopt/main.js`

## 📌 Catatan Penting

- **Ukuran sampel fix 100 gram**: Field "Ukuran Sampel" dihapus dari form karena semua sampel fix 100g
- **Pure Functions**: Semua kalkulasi di `ScoreCalc` adalah pure functions (no side effects)
- **Immutability**: Domain types menggunakan `case class` untuk immutability
- **Functional Programming**: Menggunakan function composition (`andThen`) dan higher-order functions
