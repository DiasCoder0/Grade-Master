// Logika bisnis penilaian kopi — murni (pure): tanpa DOM, tanpa AppState, tanpa var.
// Semua fungsi hanya bergantung pada parameter dan selalu mengembalikan hasil yang sama untuk input yang sama.

import scala.annotation.tailrec

object GradingLogic:

  val CutPerEquivalent: Double     = 0.5   // potongan skor per 1 ekuivalen cacat (SCA)
  val SpecialtyDefectLimit: Double = 5.0   // batas ekuivalen cacat untuk specialty
  val SpecialtyMinScore: Double    = 80.0

  // ── Higher-Order Function buatan sendiri ──────────────────────────────
  // Menjumlahkan nilai Double yang diambil dari tiap elemen lewat fungsi f.
  def sumBy[A](items: List[A])(f: A => Double): Double =
    items.foldLeft(0.0)((acc, item) => acc + f(item))

  // ── Rekursi (tail-recursive) ──────────────────────────────────────────
  // Total ekuivalen cacat: jumlah temuan × bobot ekuivalen tiap kelas.
  @tailrec
  def sumEquivalent(entries: List[DefectEntry], counts: Map[String, Int], acc: Double = 0.0): Double =
    entries match
      case Nil          => acc
      case head :: tail => sumEquivalent(tail, counts, acc + counts.getOrElse(head.name, 0) * head.equivalence)

  def scoreCut(equivalent: Double): Double = equivalent * CutPerEquivalent

  def cuppingSubtotal(attrs: List[CuppingAttribute], scores: Map[String, Double]): Double =
    sumBy(attrs)(a => scores.getOrElse(a.name, 0.0))

  def clamp(v: Double, lo: Double, hi: Double): Double = math.max(lo, math.min(hi, v))

  // ── First-class function + Function Composition ───────────────────────
  // deductCut mengembalikan fungsi (subtotal => skor akhir); lalu digabung dengan klasifikasi grade lewat andThen.
  def deductCut(cut: Double): Double => Double =
    subtotal => math.max(0.0, subtotal - cut)

  private val toGrade: Double => Grade = score => Grade.fromScore(score)

  def gradeAfterCut(cut: Double): Double => Grade =
    deductCut(cut).andThen(toGrade)

  def finalScore(subtotal: Double, cut: Double): Double = deductCut(cut)(subtotal)

  // ── Pembaruan data immutable ──────────────────────────────────────────
  def adjustCount(counts: Map[String, Int], name: String, delta: Int): Map[String, Int] =
    counts.updated(name, math.max(0, counts.getOrElse(name, 0) + delta))

  def setScore(scores: Map[String, Double], name: String, value: Double): Map[String, Double] =
    scores.updated(name, clamp(value, 0.0, 10.0))

  // ── Function chaining: filter → map → filter → map ────────────────────
  def shortName(name: String): String = name.split(" ").take(2).mkString(" ")

  def activeDefectTags(entries: List[DefectEntry], counts: Map[String, Int]): List[(String, Int)] =
    entries
      .map(d => (d.name, counts.getOrElse(d.name, 0)))
      .filter { case (_, count) => count > 0 }
      .map { case (name, count) => (shortName(name), count) }

  // ── Pencarian & statistik daftar batch ────────────────────────────────
  def filterSamples(samples: List[BatchSample], tab: String, query: String): List[BatchSample] =
    val byTab = tab match
      case "perlu"     => samples.filter(_.status == SampleStatus.PerluDinilai)
      case "ditandai"  => samples.filter(_.status == SampleStatus.Ditandai)
      case "specialty" => samples.filter(isSpecialty)
      case _           => samples
    val q = query.trim.toLowerCase
    if q.isEmpty then byTab
    else byTab.filter(s => List(s.batchCode, s.lotName, s.origin).exists(_.toLowerCase.contains(q)))

  def isSpecialty(s: BatchSample): Boolean = s.score >= SpecialtyMinScore
  def specialtyCount(samples: List[BatchSample]): Int = samples.count(isSpecialty)
  def flagCount(samples: List[BatchSample]): Int      = samples.count(_.defectCount >= 5)
  def avgScore(samples: List[BatchSample]): Double =
    if samples.isEmpty then 0.0 else samples.map(_.score).sum / samples.length

  // Menerapkan hasil penilaian ke data batch (skor, grade, jumlah cacat) — menghasilkan batch baru.
  def evaluate(batch: BatchSample, a: Assessment, defects: List[DefectEntry], attrs: List[CuppingAttribute]): BatchSample =
    val equivalent = sumEquivalent(defects, a.defectCounts)
    val score      = finalScore(cuppingSubtotal(attrs, a.cuppingScores), scoreCut(equivalent))
    batch.copy(score = score, grade = Grade.fromScore(score), defectCount = a.defectCounts.values.sum)

  // ── Presentasi nilai (tetap murni) ────────────────────────────────────
  def limitFillPercent(equivalent: Double): Int =
    clamp(equivalent / SpecialtyDefectLimit * 100.0, 0.0, 100.0).toInt

  def scalePercent(score: Double): Int =          // posisi marker pada skala 70–100
    clamp((score - 70.0) / 30.0 * 100.0, 0.0, 100.0).toInt

  def bandLabel(g: Grade): String = g match
    case Grade.Istimewa   => "Specialty \u00b7 \u2265 90"
    case Grade.LuarBiasa  => "Specialty \u00b7 85\u201389,99"
    case Grade.SangatBaik => "Specialty \u00b7 80\u201384,99"
    case Grade.Premium    => "Premium \u00b7 75\u201379,99"
    case Grade.Komersial  => "Komersial \u00b7 < 75"

  def verdict(totalEquivalent: Double, fullEquivalent: Double): String =
    if totalEquivalent > SpecialtyDefectLimit then
      "Melebihi batas 5,0 ekuivalen \u2014 tidak memenuhi syarat specialty."
    else if fullEquivalent > 0 then
      "Masih di bawah batas 5,0 ekuivalen untuk specialty, namun terdapat cacat primer (kategori 1) yang perlu ditinjau."
    else
      "Masih di bawah batas 5,0 ekuivalen untuk specialty. Tidak ada cacat primer (kategori 1) yang ditemukan."
