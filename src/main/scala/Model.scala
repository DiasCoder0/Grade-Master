// Tipe data domain — tidak menyimpan state, hanya mendefinisikan "bentuk" data

enum Grade:                                    // kategori mutu akhir kopi berdasarkan skor SCA
  case Istimewa, SangatBaik, Premium, LuarBiasa, Komersial

enum SampleStatus:                             // status proses penilaian sebuah batch
  case SudahDinilai, PerluDinilai, Ditandai, Ditinjau

case class BatchSample(
  id: String,            // ID unik internal
  batchCode: String,     // kode batch resmi, misal "BATCH-2409"
  lotName: String,       // nama lot/produk
  origin: String,        // daerah asal lengkap
  province: String,      // nama provinsi
  process: String,       // metode pengolahan: Basah, Natural, Madu, dll
  defectCount: Int,      // total temuan cacat
  score: Double,         // skor akhir setelah potongan cacat
  grade: Grade,
  status: SampleStatus,
  date: String,          // tanggal pendek, misal "12 Mar"
  producer: String,
  variety: String,       // varietas kopi
  altitude: String,      // ketinggian kebun (mdpl)
  harvestSeason: String,
  arrivalDate: String,
  weight: Double,        // berat sampel (gram)
  sampleSize: Int,       // subsampel penilaian, default 100 g
  moisture: Double,      // kadar air (%)
  waterActivity: Double, // aktivitas air (aw)
  roastLevel: String,
  restDays: Int          // hari istirahat biji setelah sangrai
)

case class DefectEntry(                        // definisi satu kelas cacat — immutable, tanpa counter
  name: String,
  description: String,
  equivalence: Double,  // nilai per temuan — penuh=1.0, sebagian=0.2
  isFull: Boolean       // true = Kategori 1, false = Kategori 2
)

case class CuppingAttribute(                   // definisi satu atribut cupping — immutable, tanpa skor
  name: String,
  description: String,
  isConsistency: Boolean // true = Uniformity/Clean cup/Sweetness (maks 10 tiap cangkir)
)

// Hasil penilaian satu batch. Semua perubahan dilakukan lewat .copy(...), tidak ada mutasi.
case class Assessment(
  batchId: String,
  defectCounts: Map[String, Int],        // nama cacat -> jumlah temuan
  cuppingScores: Map[String, Double],    // nama atribut -> skor 0–10
  flavorNotes: Set[String],
  notes: String
)

object Grade:
  def fromScore(score: Double): Grade =        // konversi angka ke kategori SCA
    if score >= 90      then Grade.Istimewa
    else if score >= 85 then Grade.LuarBiasa
    else if score >= 80 then Grade.SangatBaik
    else if score >= 75 then Grade.Premium
    else                     Grade.Komersial

  def label(g: Grade): String = g match        // teks label untuk badge
    case Grade.Istimewa   => "Istimewa"
    case Grade.LuarBiasa  => "Luar biasa"
    case Grade.SangatBaik => "Sangat baik"
    case Grade.Premium    => "Premium"
    case Grade.Komersial  => "Komersial"

  def badgeClass(g: Grade): String = g match   // CSS class badge warna
    case Grade.Istimewa   => "badge badge-istimewa"
    case Grade.LuarBiasa  => "badge badge-luarbiasa"
    case Grade.SangatBaik => "badge badge-sangatbaik"
    case Grade.Premium    => "badge badge-premium"
    case Grade.Komersial  => "badge badge-premium"

object SampleStatus:
  def label(s: SampleStatus): String = s match
    case SampleStatus.SudahDinilai => "Sudah dinilai"
    case SampleStatus.PerluDinilai => "Perlu dinilai"
    case SampleStatus.Ditandai     => "Ditandai"
    case SampleStatus.Ditinjau     => "Ditinjau"

  def badgeClass(s: SampleStatus): String = s match
    case SampleStatus.SudahDinilai => "badge badge-sudah"
    case SampleStatus.PerluDinilai => "badge badge-perlu"
    case SampleStatus.Ditandai     => "badge badge-ditandai"
    case SampleStatus.Ditinjau     => "badge badge-ditinjau"
