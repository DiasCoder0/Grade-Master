# GradeMaster — Penilaian Kopi Hijau

Aplikasi web untuk mencatat dan menilai mutu kopi hijau (green coffee) menggunakan standar **SCA 2004** (Specialty Coffee Association). Dibangun sepenuhnya dengan **Scala 3** yang dikompilasi ke JavaScript lewat **Scala.js** — tidak ada framework front-end tambahan.

> [!NOTE]
> Project ini dibuat untuk penilaian mata kuliah **Pemrograman Fungsional**.
> Semua source code di sini hanya untuk pembelajaran.

---

## Fitur

| Halaman | Fungsi |
|---------|--------|
| **Dashboard** | Daftar semua batch sampel, statistik ringkas, filter tab, dan pencarian real-time |
| **Sampel Baru** | Form pencatatan identitas batch dan data fisik sampel (kadar air, berat, sangrai) |
| **Cacat** | Counter interaktif untuk 12 kelas cacat SCA — ekuivalen dihitung otomatis |
| **Cupping** | Penilaian 10 atribut SCA dengan dot-bar visual dan input skor presisi (0–10, step 0.25) |
| **Laporan** | Laporan grade final dengan ringkasan skor, atribut, dan cacat yang siap dicetak |

---

## Teknologi

- **Scala 3.3.3** — bahasa utama, dikompilasi ke JS lewat Scala.js
- **Scala.js 1.16.0** — mengompilasi Scala ke JavaScript yang berjalan di browser
- **scalajs-dom 2.8.0** — library untuk manipulasi DOM dari Scala
- **sbt 1.10.1** — build tool
- Tidak menggunakan framework UI (React, Vue, dll) — DOM dibangun secara imperatif

---

## Struktur Project

```
GradeMaster/
├── build.sbt                        # konfigurasi project & dependensi
├── project/
│   ├── build.properties             # versi sbt (1.10.1)
│   └── plugins.sbt                  # plugin sbt-scalajs
├── src/
│   ├── aset/
│   │   └── Cup Coffe.png            # aset logo asli
│   └── main/
│       ├── resource/
│       │   ├── index.html           # HTML shell — hanya berisi <div id="app">
│       │   ├── style.css            # seluruh styling aplikasi
│       │   └── logo.png             # logo yang dipakai di sidebar & laporan
│       └── scala/
│           ├── Main.scala           # entry point — menunggu DOM lalu mount App
│           ├── App.scala            # root renderer & router antar halaman
│           ├── Model.scala          # tipe data domain (BatchSample, Grade, dll)
│           ├── AppState.scala       # state global + seed data + computed values
│           ├── Components.scala     # komponen UI yang dipakai ulang (sidebar, badge, dll)
│           ├── PageDashboard.scala  # halaman daftar batch
│           ├── PageSampelBaru.scala # form pencatatan sampel
│           ├── PageCacat.scala      # identifikasi & penghitungan cacat
│           ├── PageCupping.scala    # penilaian atribut cupping
│           └── PageLaporan.scala    # laporan grade final
└── target/
    └── scala-3.3.3/
        └── grademaster-fastopt/
            └── main.js              # output build Scala.js (dihasilkan otomatis)
```

---

## Penjelasan File Scala

### `Main.scala`
Entry point aplikasi. Menunggu DOM browser selesai dimuat, lalu memanggil `App.mount()` pada elemen `#app`.

### `App.scala`
Router sederhana. Menyimpan fungsi `navigateTo()` yang mengganti `AppState.currentPage` lalu me-render ulang seluruh UI. `renderPage()` memilih komponen halaman yang sesuai lewat pattern matching.

### `Model.scala`
Mendefinisikan semua tipe data tanpa menyimpan state:
- `Grade` — enum kategori mutu (Istimewa, Luar Biasa, Sangat Baik, Premium, Komersial)
- `SampleStatus` — enum status penilaian (Sudah dinilai, Perlu dinilai, Ditandai, Ditinjau)
- `BatchSample` — data lengkap satu lot kopi
- `DefectEntry` — satu kelas cacat dengan counter mutable (`var count`)
- `CuppingAttribute` — satu atribut cupping dengan skor mutable (`var score`)

### `AppState.scala`
State global seluruh aplikasi — satu-satunya tempat data disimpan dan diubah:
- `currentPage`, `selectedBatchId`, `filterTab`, `searchQuery` — state navigasi & UI
- `fullDefects`, `partialDefects` — data cacat SCA Kategori 1 & 2
- `cuppingAttrs` — 10 atribut penilaian SCA 2004
- `samples` — seed data 7 batch kopi dari berbagai daerah Indonesia
- Computed properties: `filteredSamples`, `totalDefectEquiv`, `finalScore`, dll

### `Components.scala`
Komponen UI yang dipakai ulang di semua halaman:
- `el()`, `div()`, `span()` — helper pembuat elemen DOM
- `renderSidebar()` — navigasi kiri dengan logo PNG
- `pageHeader()` — judul halaman + elemen kanan opsional
- `searchBar()` — input pencarian real-time
- `gradeBadge()`, `statusBadge()` — badge berwarna
- `toast()` — notifikasi popup bawah layar

### `PageDashboard.scala`
Membangun tabel daftar batch dengan filter tab dan search. Klik baris = pilih batch dan navigasi ke form.

### `PageSampelBaru.scala`
Form 2-kolom: identitas batch (kiri) + info sesi cupping (kanan). Data diisi dari `AppState.selectedBatch`.

### `PageCacat.scala`
Counter interaktif per kelas cacat. Setiap klik `+`/`−` mengubah `DefectEntry.count` di AppState dan me-refresh panel ekuivalen di kanan tanpa rebuild halaman.

### `PageCupping.scala`
Dot-bar 10 kotak per atribut — klik dot atau ketik input angka untuk mengubah skor. Panel grade kanan diperbarui live setiap ada perubahan.

### `PageLaporan.scala`
Halaman read-only berisi laporan lengkap: identitas sampel, blok skor gelap, grid bar atribut, ringkasan cacat, dan panel jejak audit.

---

## Cara Menjalankan

**1. Clone dan masuk ke folder project:**
```bash
git clone <url-repo>
cd GradeMaster
```

**2. Build Scala.js (butuh sbt dan JDK):**
```bash
sbt fastLinkJS
```
Output JS akan ada di `target/scala-3.3.3/grademaster-fastopt/main.js`

**3. Jalankan web server lokal dari folder resource:**
```bash
# Python
python -m http.server 5500 --directory src/main/resource

# Atau pakai Live Server di VS Code / Kiro
# buka src/main/resource/index.html
```

**4. Buka browser:**
```
http://localhost:5500
```

> **Catatan:** File `index.html` harus dibuka lewat HTTP server (bukan `file://`) karena memuat `main.js` dari path relatif.

---

## Alur Penggunaan

```
Dashboard  →  klik batch  →  Sampel Baru  →  Identifikasi Cacat
                                                      ↓
                             Laporan Grade  ←  Cupping SCA 2004
```

1. **Dashboard** — lihat semua batch, filter, cari
2. **Sampel Baru** — isi/cek data identitas dan persiapan sampel
3. **Cacat** — hitung temuan cacat per kelas dengan counter
4. **Cupping** — nilai 10 atribut SCA, lihat skor final live
5. **Laporan** — kunci grade dan lihat laporan lengkap

---

## Rumus Penilaian (SCA 2004)

```
Skor Akhir = Subtotal Cupping − Potongan Cacat

Potongan Cacat = Total Ekuivalen × 0,5 poin

Total Ekuivalen = Σ(cacat penuh × 1,0) + Σ(cacat sebagian × 0,2)

Batas Specialty = ≤ 5,0 ekuivalen & skor ≥ 80
```

| Skor | Grade |
|------|-------|
| ≥ 90 | Istimewa |
| 85–89,99 | Luar Biasa |
| 80–84,99 | Sangat Baik |
| 75–79,99 | Premium |
| < 75 | Komersial |
