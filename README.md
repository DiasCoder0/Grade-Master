# GradeMaster — Penilaian Kopi Hijau

Aplikasi web penilaian mutu kopi hijau menggunakan standar **SCA 2004**. Dibangun dengan **Scala 3** dikompilasi ke JavaScript lewat **Scala.js** — tanpa framework front-end.

> Project ini dibuat untuk penilaian mata kuliah **Pemrograman Fungsional**.

---

## Fitur

| Halaman | Role | Fungsi |
|---------|------|--------|
| **Login** | Semua | Kartu demo sekali klik, validasi ke SQLite |
| **Dashboard** | Semua | Daftar batch, statistik, filter tab, pencarian, tampilan tabel/list |
| **Sampel Baru** | Q-Grader | Form pencatatan identitas & persiapan batch — disimpan ke DB |
| **Cacat** | Q-Grader | Counter 12 kelas cacat SCA, panel ekuivalen live, write-through ke DB |
| **Cupping** | Q-Grader | Dot-bar 10 atribut SCA, skor real-time, catatan flavor, simpan ke DB |
| **Laporan** | Semua | Laporan grade final dengan ringkasan skor, atribut, dan cacat |
| **Kelola Akun** | Admin | Tambah/hapus pengguna, unduh database `.sqlite` / dump `.sql` |

---

## Teknologi

| | |
|-|-|
| **Scala 3.3.3** | Bahasa utama |
| **Scala.js 1.16.0** | Kompilasi Scala → JavaScript |
| **scalajs-dom 2.8.0** | Manipulasi DOM dari Scala |
| **sql.js 1.10.3** | SQLite di browser via WebAssembly (lokal, tanpa server) |
| **sbt 1.10.1** | Build tool |

---

## Struktur Folder

```
GradeMaster/
├── build.sbt                     # konfigurasi project & auto-copy main.js ke docs/
├── project/
│   ├── build.properties          # versi sbt
│   └── plugins.sbt               # plugin sbt-scalajs
│
├── docs/                         # WEB ROOT — serve folder ini
│   ├── index.html                # HTML shell
│   ├── style.css                 # seluruh styling aplikasi
│   ├── logo.png                  # logo sidebar & laporan
│   ├── main.js                   # output build Scala.js (di-generate otomatis)
│   └── sqljs/
│       ├── sql-wasm.js           # sql.js runtime (lokal)
│       └── sql-wasm.wasm         # SQLite WebAssembly binary
│
├── src/main/scala/
│   ├── controller/
│   │   ├── Main.scala            # entry point — init DB lalu mount App
│   │   └── App.scala             # router & role guard
│   ├── model/
│   │   ├── Model.scala           # tipe data domain + pure functions
│   │   ├── AppState.scala        # state global, HOF, rekursi, computed props
│   │   ├── AuthState.scala       # autentikasi + hak akses per role
│   │   └── Database.scala        # layer SQLite (init, migrate, seed, CRUD)
│   └── view/
│       ├── Components.scala      # sidebar, badge, toast, helper DOM
│       ├── PageLogin.scala       # login dengan kartu demo interaktif
│       ├── PageDashboard.scala   # daftar batch + statistik
│       ├── PageSampelBaru.scala  # form pencatatan sampel
│       ├── PageCacat.scala       # identifikasi cacat
│       ├── PageCupping.scala     # penilaian cupping
│       ├── PageLaporan.scala     # laporan grade final
│       └── PageKelolaAkun.scala  # manajemen akun (admin only)
│
├── design/
│   └── grademaster.pen           # file desain Penpot (mockup UI)
│
└── README.md
```

---

## Cara Menjalankan

### 1. Build

```powershell
cd GradeMaster
sbt fastLinkJS
# main.js otomatis ter-copy ke docs/
```

### 2. Jalankan web server

```powershell
python -m http.server 5500 --directory docs
```

Atau klik kanan `docs/index.html` → **Open with Live Server** di VS Code / Kiro.

### 3. Buka browser

```
http://localhost:5500
```

> `index.html` harus dibuka lewat HTTP (bukan `file://`) karena WASM dan modul JS memerlukan origin yang valid.

---

## Akun Demo

| Role | Email | Password |
|------|-------|----------|
| Q-Grader | `aulia@grademaster.id` | `grademaster2025` |
| Admin | `admin@grademaster.id` | `admin2025` |

Di halaman login, klik kartu akun di panel kiri — form terisi otomatis.

---

## Database

Database berjalan di **memori browser** via sql.js (SQLite + WebAssembly) dan dipersist ke `localStorage` browser (key: `grademaster.sqlite.b64`). Data tetap ada setelah reload selama browser yang sama dipakai.

Untuk mengambil file database-nya: login sebagai Admin → **Kelola Akun** → tombol **Unduh database (.sqlite)** atau **Unduh dump SQL (.sql)**.

### Tabel

| Tabel | Isi |
|-------|-----|
| `users` | Akun pengguna (name, email, password, role, lab) |
| `samples` | Data batch kopi (identitas, skor, grade, status) |
| `defect_counts` | Hitungan cacat per batch per kelas |
| `cupping_scores` | Skor per atribut cupping per batch |

---

## Alur Penggunaan (Q-Grader)

```
Login → Dashboard → pilih/buat batch → Sampel Baru → Cacat → Cupping → Laporan
```

## Alur Penggunaan (Admin)

```
Login → Dashboard (read-only) → Laporan  |  Kelola Akun → tambah/hapus pengguna
```

---

## Rumus Penilaian SCA 2004

```
Skor Akhir     = Subtotal Cupping − Potongan Cacat
Potongan Cacat = Total Ekuivalen × 0,5
Total Ekuivalen = Σ(cacat penuh × 1,0) + Σ(cacat sebagian × 0,2)
Syarat Specialty: ekuivalen ≤ 5,0 DAN skor ≥ 80
```

| Skor | Grade |
|------|-------|
| ≥ 90 | Istimewa |
| 85–89,99 | Luar Biasa |
| 80–84,99 | Sangat Baik |
| 75–79,99 | Premium |
| < 75 | Komersial |

---

## Arsitektur (MVC)

```
User Input
    │
    ▼
View (Page*.scala)          ← render DOM, tangkap event
    │  ▲
    │  │ re-render
    ▼  │
Controller (App.scala)      ← router, role guard, navigateTo()
    │
    ▼
Model (AppState / AuthState / Database)
    ├── AppState   — state navigasi, computed props, HOF, rekursi
    ├── AuthState  — login/logout, canAccess(page)
    └── Database   — SQLite CRUD, seed, persist ke localStorage
```

### Teknik Fungsional yang Dipakai

| Teknik | Lokasi |
|--------|--------|
| Pure functions | `ScoreCalc`, `Grade.fromScore`, `Grade.label` |
| Function composition (`andThen`) | `Grade.gradeLabel`, `Grade.gradeLabelAndClass` |
| Higher-order functions | `AppState.applyFilter`, `AppState.sortBy` |
| First-class functions | `AppState.filterPredicates` (Map of lambdas) |
| Lambda / function value | `AppState.isHighDefect`, `AppState.isAboveAverage` |
| Function chaining | `AppState.activeDefectTags`, `AppState.summaryByGrade` |
| Rekursi | `AppState.accumDefectEquiv` |
| Immutability | Semua domain type pakai `case class` |
