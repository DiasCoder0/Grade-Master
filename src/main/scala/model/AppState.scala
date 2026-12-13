// State global aplikasi — katalog cacat/cupping di memori,
// data sampel & hasil penilaian dipersist ke SQLite lewat Database.

package model

import model.*

enum Page:
  case Dashboard, SampelBaru, Cacat, Cupping, Laporan, KelolaAkun

object AppState:

  // ── Navigasi & UI ──────────────────────────────────────────────────────
  var currentPage: Page               = Page.Dashboard
  var selectedBatchId: Option[String] = None
  var filterTab: String               = "semua"
  var searchQuery: String              = ""

  // ── Data sampel — dimuat dari SQLite, tidak lagi seed hardcoded ─────────
  var samples: Array[BatchSample] = Array.empty

  def reloadAll(): Unit =
    samples = Database.loadSamples()

  // ── Katalog cacat SCA (definisi kelas — tetap statis) ───────────────────
  val fullDefects: Array[DefectEntry] = Array(
    DefectEntry("Biji hitam",              "Biji hitam atau cokelat gelap",    1.0, true),
    DefectEntry("Biji asam",               "Aroma cuka atau fermentasi",       1.0, true),
    DefectEntry("Kerusakan jamur",         "Jamur terlihat atau aroma apek",   1.0, true),
    DefectEntry("Benda asing",             "Batu, ranting, kaca",              1.0, true),
    DefectEntry("Serangan serangga berat", "Tiga lubang atau lebih",           1.0, true)
  )

  val partialDefects: Array[DefectEntry] = Array(
    DefectEntry("Biji muda",                "Pucat, tipis, tanpa celah",         0.2, false),
    DefectEntry("Pecah / terkelupas",       "Pecahan di bawah setengah biji",    0.2, false),
    DefectEntry("Kulit tanduk",             "Kulit masih menempel",              0.2, false),
    DefectEntry("Biji terapung",            "Ringan, pucat, massa rendah",        0.2, false),
    DefectEntry("Biji pucat",               "Warna pucat dan pudar",             0.2, false),
    DefectEntry("Luka pulper",              "Bekas luka cakram pulper",          0.2, false),
    DefectEntry("Serangan serangga ringan", "Hanya satu atau dua lubang",        0.2, false)
  )

  // ── Katalog atribut cupping SCA 2004 ────────────────────────────────────
  val cuppingAttrs: Array[CuppingAttribute] = Array(
    CuppingAttribute("Fragrance",  "Aroma kering dan basah",         false, 8.5,  8.5),
    CuppingAttribute("Flavor",     "Rasa gabungan dan retronasal",   false, 8.75, 8.75),
    CuppingAttribute("Aftertaste", "Panjang dan mutu akhir rasa",    false, 8.25, 8.25),
    CuppingAttribute("Acidity",    "Kecerahan dan kelancaran",      false, 8.5,  8.5),
    CuppingAttribute("Body",       "Bobot dan tekstur di mulut",    false, 8.25, 8.25),
    CuppingAttribute("Balance",    "Harmoni antar atribut",          false, 8.5,  8.5),
    CuppingAttribute("Uniformity", "2 poin per cangkir identik",     true,  10.0, 10.0),
    CuppingAttribute("Clean cup",  "Bebas off-flavour",              true,  10.0, 10.0),
    CuppingAttribute("Sweetness",  "Rasa manis di tiap cangkir",     true,  10.0, 10.0),
    CuppingAttribute("Overall",    "Penilaian holistik cupper",      false, 8.75, 8.75)
  )

  var flavorNotesActive: Set[String] = Set.empty
  var cuppingNotes: String = ""

  // ── Muat konteks batch terpilih dari SQLite ─────────────────────────────
  // Dipanggil setiap kali batch dipilih (dashboard, form sampel, laporan):
  // hitungan cacat, skor cupping, dan catatan diisi ulang dari tabel DB.
  def loadBatchContext(): Unit =
    selectedBatchId match
      case Some(id) =>
        val counts = Database.loadDefectCounts(id)
        for d <- fullDefects ++ partialDefects do d.count = counts.getOrElse(d.name, 0)
        val scores = Database.loadCuppingScores(id)
        for a <- cuppingAttrs do a.score = scores.getOrElse(a.name, a.defaultScore)
        selectedBatch match
          case Some(s) =>
            flavorNotesActive = parseFlavor(s.flavorNotes)
            cuppingNotes      = s.cuppingNotes
          case None =>
            flavorNotesActive = Set.empty
            cuppingNotes      = ""
      case None =>
        for d <- fullDefects ++ partialDefects do d.count = 0
        for a <- cuppingAttrs do a.score = a.defaultScore
        flavorNotesActive = Set.empty
        cuppingNotes = ""

  private def parseFlavor(csv: String): Set[String] =
    if csv == null || csv.trim.isEmpty then Set.empty
    else csv.split(",").map(_.trim).filter(_.nonEmpty).toSet

  // Kunci batch aktif — dipakai semua operasi tulis per-batch
  def activeBatchKey: String = selectedBatchId.getOrElse("draft")

  // ── Operasi tulis yang langsung dipersist ke SQLite ─────────────────────
  def saveDefectCount(entry: DefectEntry): Unit =
    Database.saveDefect(activeBatchKey, entry.name, entry.count)

  def clearDefectCounts(): Unit =
    for d <- fullDefects ++ partialDefects do d.count = 0
    Database.clearDefects(activeBatchKey)

  def saveCuppingScore(attr: CuppingAttribute): Unit =
    Database.saveCupping(activeBatchKey, attr.name, attr.score)

  def resetCupping(): Unit =
    for a <- cuppingAttrs do a.score = a.defaultScore
    Database.clearCupping(activeBatchKey)

  def saveCuppingNotes(): Unit =
    Database.updateNotes(activeBatchKey, flavorNotesActive.mkString(","), cuppingNotes)

  def saveGrade(): Unit =
    selectedBatchId.foreach { id =>
      Database.updateSampleScore(id, finalScore,
        Grade.fromScore(finalScore).toString, SampleStatus.SudahDinilai.toString)
      reloadAll()
    }

  // ── HOF BUATAN SENDIRI ─────────────────────────────────────────────────
  // applyFilter adalah Higher-Order Function yang dirancang sendiri.
  // Menerima fungsi predicate (BatchSample => Boolean) sebagai parameter,
  // lalu menerapkannya ke seluruh koleksi samples.
  // Dipakai oleh filteredSamples dan semua tab filter di dashboard.
  def applyFilter(predicate: BatchSample => Boolean): Array[BatchSample] =
    samples.filter(predicate)

  // sortBy juga HOF — menerima fungsi ekstraktor nilai sebagai parameter
  // untuk menentukan kriteria pengurutan. Dipakai di stat summary.
  def sortBy[A: Ordering](key: BatchSample => A): Array[BatchSample] =
    samples.sortBy(key)

  // ── REKURSI ────────────────────────────────────────────────────────────
  // accumDefectEquiv menghitung total ekuivalen cacat dari list secara rekursif.
  // Setiap pemanggilan memproses satu elemen (head) lalu memanggil dirinya
  // sendiri untuk sisa list (tail) sampai list kosong (base case).
  // Dipakai oleh totalFullEquiv dan totalPartialEquiv.
  def accumDefectEquiv(entries: List[DefectEntry]): Double =
    entries match
      case Nil          => 0.0                                          // base case: list kosong
      case head :: tail => (head.count.toDouble * head.equivalence)    // proses head
                           + accumDefectEquiv(tail)                    // rekursi ke tail

  // ── FUNCTION CHAINING (3+ operasi berantai) ────────────────────────────
  // activeDefectTags: filter → map → toSeq — tiga operasi berantai
  // pada satu koleksi untuk menghasilkan tag ringkasan cacat yang aktif.
  def activeDefectTags: Seq[(String, Int)] =
    (fullDefects ++ partialDefects)
      .toList
      .filter(_.count > 0)                                             // 1. saring yang ada temuan
      .map(d => (d.name.split(" ").take(2).mkString(" "), d.count))   // 2. ubah ke (nama, jumlah)
      .sortBy(-_._2)                                                   // 3. urutkan terbanyak dulu

  // summaryByGrade: filter → groupBy → map — tiga operasi berantai
  // menghasilkan ringkasan jumlah batch per kategori grade.
  // Dipakai di stat panel dashboard untuk menampilkan distribusi grade.
  def summaryByGrade: Map[String, Int] =
    samples
      .filter(_.status == SampleStatus.SudahDinilai)                  // 1. hanya yang sudah dinilai
      .groupBy(s => Grade.label(s.grade))                             // 2. kelompokkan per grade
      .map((gradeLabel, list) => gradeLabel -> list.length)           // 3. hitung jumlah per grup

  // ── FIRST-CLASS FUNCTION ───────────────────────────────────────────────
  // filterPredicates adalah Map yang menyimpan fungsi sebagai nilai.
  // Fungsi diperlakukan seperti data — disimpan dalam collection,
  // diambil berdasarkan key string, dan dieksekusi saat dibutuhkan.
  val filterPredicates: Map[String, BatchSample => Boolean] = Map(
    "semua"     -> (_   => true),
    "perlu"     -> (s   => s.status == SampleStatus.PerluDinilai),
    "ditandai"  -> (s   => s.status == SampleStatus.Ditandai),
    "specialty" -> (s   => s.score >= 80)
  )

  // ── LAMBDA EXPRESSION ─────────────────────────────────────────────────
  // isHighDefect dan isAboveAverage adalah lambda yang disimpan sebagai val —
  // dipakai langsung di filteredSamples dan stat card flagCount.
  val isHighDefect: BatchSample => Boolean  = s => s.defectCount >= 5
  val isAboveAverage: BatchSample => Boolean = s => s.score > avgScore

  // ── Computed properties — menggunakan fungsi-fungsi di atas ────────────

  def selectedBatch: Option[BatchSample] =
    selectedBatchId.flatMap(id => samples.find(_.id == id))

  // filteredSamples menggunakan HOF applyFilter + filterPredicates (first-class function)
  // lalu dilanjutkan dengan filter pencarian (chaining tambahan)
  def filteredSamples: Array[BatchSample] =
    val predicate = filterPredicates.getOrElse(filterTab, _ => true)  // ambil fungsi dari Map
    val base      = applyFilter(predicate)                             // terapkan via HOF
    if searchQuery.trim.isEmpty then base
    else
      val q = searchQuery.toLowerCase
      base.filter(s => s.batchCode.toLowerCase.contains(q)
                    || s.lotName.toLowerCase.contains(q)
                    || s.origin.toLowerCase.contains(q))

  // Kalkulasi cacat menggunakan REKURSI (accumDefectEquiv)
  def totalFullEquiv: Double     = accumDefectEquiv(fullDefects.toList)
  def totalPartialEquiv: Double  = accumDefectEquiv(partialDefects.toList)
  def totalDefectEquiv: Double   = totalFullEquiv + totalPartialEquiv

  // Kalkulasi skor menggunakan PURE FUNCTION dari ScoreCalc
  def scoreCutEstimate: Double = ScoreCalc.scoreCut(totalDefectEquiv)
  def cuppingSubtotal: Double  = ScoreCalc.cuppingSubtotal(cuppingAttrs.toSeq)
  def finalScore: Double        = ScoreCalc.finalScore(cuppingSubtotal, scoreCutEstimate)

  // Stat card — menggunakan lambda isHighDefect dan applyFilter (HOF)
  def specialtyCount: Int = applyFilter(_.score >= 80).length
  def flagCount: Int      = applyFilter(isHighDefect).length          // pakai lambda
  def avgScore: Double    =
    if samples.isEmpty then 0.0 else samples.map(_.score).sum / samples.length

