// Tipe data domain — tidak menyimpan state, hanya mendefinisikan "bentuk" data

package model

enum Grade:
  case Istimewa, SangatBaik, Premium, LuarBiasa, Komersial

enum SampleStatus:
  case SudahDinilai, PerluDinilai, Ditandai, Ditinjau

// ── ROLE: dua peran pengguna sistem ────────────────────────────────────────
// QGrader: alur penilaian penuh (sampel, cacat, cupping, laporan)
// Admin:   hanya manajemen akun dan melihat laporan
enum Role(val label: String):
  case QGrader extends Role("Q-Grader")
  case Admin   extends Role("Admin")

object Role:
  // konversi string DB ("admin" / "qgrader") ke nilai Role
  def fromName(s: String): Role = s.trim.toLowerCase match
    case "admin" => Role.Admin
    case _       => Role.QGrader

case class BatchSample(                        // ── IMMUTABILITY: case class 1 ──
  id: String,
  batchCode: String,
  lotName: String,
  origin: String,
  province: String,
  process: String,
  defectCount: Int,
  score: Double,
  grade: Grade,
  status: SampleStatus,
  date: String,
  producer: String,
  variety: String,
  altitude: String,
  harvestSeason: String,
  arrivalDate: String,
  weight: Double,
  sampleSize: Int,
  moisture: Double,
  waterActivity: Double,
  roastLevel: String,
  restDays: Int,
  cuppingNotes: String = "",   // catatan cita rasa — dipersist ke SQLite
  flavorNotes: String = ""     // tag rasa aktif — dipersist ke SQLite
)

case class DefectEntry(                        // ── IMMUTABILITY: case class 2 ──
  name: String,
  description: String,
  equivalence: Double,
  isFull: Boolean,
  var count: Int = 0
)

case class CuppingAttribute(                   // ── IMMUTABILITY: case class 3 ──
  name: String,
  description: String,
  isConsistency: Boolean,
  defaultScore: Double,        // skor awal saat batch belum dinilai di SQLite
  var score: Double            // skor aktif — di-update write-through ke DB
)

// ── PURE FUNCTION 1-3: Grade companion object ──────────────────────────────
// Semua fungsi di sini pure — output hanya bergantung pada input,
// tidak membaca/menulis state apapun di luar fungsinya.
object Grade:

  // Pure Function 1 — konversi skor ke kategori Grade (SCA 2004)
  def fromScore(score: Double): Grade =
    if score >= 90      then Grade.Istimewa
    else if score >= 85 then Grade.LuarBiasa
    else if score >= 80 then Grade.SangatBaik
    else if score >= 75 then Grade.Premium
    else                     Grade.Komersial

  // Pure Function 2 — teks label dari nilai Grade
  def label(g: Grade): String = g match
    case Grade.Istimewa   => "Istimewa"
    case Grade.LuarBiasa  => "Luar biasa"
    case Grade.SangatBaik => "Sangat baik"
    case Grade.Premium    => "Premium"
    case Grade.Komersial  => "Komersial"

  // Pure Function 3 — CSS class badge dari nilai Grade
  def badgeClass(g: Grade): String = g match
    case Grade.Istimewa   => "badge badge-istimewa"
    case Grade.LuarBiasa  => "badge badge-luarbiasa"
    case Grade.SangatBaik => "badge badge-sangatbaik"
    case Grade.Premium    => "badge badge-premium"
    case Grade.Komersial  => "badge badge-premium"

  // ── FUNCTION COMPOSITION (andThen) ──────────────────────────────────────
  // gradeLabel menyusun dua pure function dengan andThen:
  // fromScore menghasilkan Grade → label menghasilkan String.
  // Dipakai di PageLaporan dan PageCupping untuk menampilkan teks grade
  // dari angka skor tanpa perlu dua pemanggilan terpisah.
  val gradeLabel: Double => String = fromScore andThen label

  // gradeAndBadge: pipeline tiga langkah — skor → Grade → label → CSS class
  // Dipakai di PageDashboard untuk menyiapkan data badge dalam satu ekspresi.
  val gradeLabelAndClass: Double => (String, String) =
    (s: Double) => (gradeLabel(s), badgeClass(fromScore(s)))

// ── PURE FUNCTION 4-5: SampleStatus companion object ───────────────────────
object SampleStatus:

  // Pure Function 4 — teks label status
  def label(s: SampleStatus): String = s match
    case SampleStatus.SudahDinilai => "Sudah dinilai"
    case SampleStatus.PerluDinilai => "Perlu dinilai"
    case SampleStatus.Ditandai     => "Ditandai"
    case SampleStatus.Ditinjau     => "Ditinjau"

  // Pure Function 5 — CSS class badge status
  def badgeClass(s: SampleStatus): String = s match
    case SampleStatus.SudahDinilai => "badge badge-sudah"
    case SampleStatus.PerluDinilai => "badge badge-perlu"
    case SampleStatus.Ditandai     => "badge badge-ditandai"
    case SampleStatus.Ditinjau     => "badge badge-ditinjau"

// ── PURE FUNCTION 6: Kalkulasi skor SCA 2004 ───────────────────────────────
// Semua fungsi di sini menerima data sebagai parameter dan mengembalikan
// hasil tanpa membaca state global — benar-benar pure.
object ScoreCalc:

  // Pure Function 6a — hitung total ekuivalen dari list DefectEntry
  // Input: list entri cacat; Output: total nilai ekuivalen
  def totalEquiv(entries: Seq[DefectEntry]): Double =
    entries.map(d => d.count.toDouble * d.equivalence).sum

  // Pure Function 6b — hitung potongan skor dari total ekuivalen (rumus SCA)
  def scoreCut(totalEquiv: Double): Double = totalEquiv * 0.5

  // Pure Function 6c — hitung skor akhir dari subtotal cupping dan potongan cacat
  def finalScore(cuppingSubtotal: Double, cut: Double): Double =
    math.max(0.0, cuppingSubtotal - cut)

  // Pure Function 6d — cek apakah sampel memenuhi syarat specialty
  // Syarat SCA: skor >= 80 DAN ekuivalen cacat <= 5.0
  def isSpecialty(score: Double, defectEquiv: Double): Boolean =
    score >= 80.0 && defectEquiv <= 5.0

  // Pure Function 6e — hitung subtotal dari list atribut cupping
  def cuppingSubtotal(attrs: Seq[CuppingAttribute]): Double =
    attrs.map(_.score).sum

  // Pure Function 6f — format skor ke string dengan koma (format Indonesia)
  def formatScore(score: Double, decimals: Int = 2): String =
    val fmt = if decimals == 1 then f"$score%.1f" else f"$score%.2f"
    fmt.replace('.', ',')
