// State global aplikasi — semua halaman baca/tulis ke sini saat navigasi

package model

import model.*

enum Page:
  case Dashboard, SampelBaru, Cacat, Cupping, Laporan

object AppState:

  // ── Navigasi & UI ──────────────────────────────────────────────────────
  var currentPage: Page               = Page.Dashboard
  var selectedBatchId: Option[String] = None
  var filterTab: String               = "semua"
  var searchQuery: String             = ""

  // ── Data cacat ─────────────────────────────────────────────────────────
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
    DefectEntry("Biji terapung",            "Ringan, pucat, massa rendah",       0.2, false),
    DefectEntry("Biji pucat",               "Warna pucat dan pudar",             0.2, false),
    DefectEntry("Luka pulper",              "Bekas luka cakram pulper",          0.2, false),
    DefectEntry("Serangan serangga ringan", "Hanya satu atau dua lubang",        0.2, false)
  )

  // ── Atribut cupping SCA 2004 ───────────────────────────────────────────
  val cuppingAttrs: Array[CuppingAttribute] = Array(
    CuppingAttribute("Fragrance",  "Aroma kering dan basah",         false, 8.5),
    CuppingAttribute("Flavor",     "Rasa gabungan dan retronasal",   false, 8.75),
    CuppingAttribute("Aftertaste", "Panjang dan mutu akhir rasa",    false, 8.25),
    CuppingAttribute("Acidity",    "Kecerahan dan kelancaran",       false, 8.5),
    CuppingAttribute("Body",       "Bobot dan tekstur di mulut",     false, 8.25),
    CuppingAttribute("Balance",    "Harmoni antar atribut",          false, 8.5),
    CuppingAttribute("Uniformity", "2 poin per cangkir identik",     true,  10.0),
    CuppingAttribute("Clean cup",  "Bebas off-flavour",              true,  10.0),
    CuppingAttribute("Sweetness",  "Rasa manis di tiap cangkir",     true,  10.0),
    CuppingAttribute("Overall",    "Penilaian holistik cupper",      false, 8.75)
  )

  var flavorNotesActive: Set[String] = Set("melati", "jeruk siam", "gula aren")
  var cuppingNotes: String =
    "Aroma melati dan jeruk siam pada kerak kering. Cangkir bersih dan seragam di kelima cangkir; " +
    "manis gula aren membawa akhir rasa. Sedikit astringen pada aftertaste cangkir 3, selabihnya seimbang."

  // ── Seed data 7 batch sampel ───────────────────────────────────────────
  val samples: Array[BatchSample] = Array(
    BatchSample("b1","BATCH-2409","Gayo Wine Lot 14","Gayo, Aceh","Aceh","Basah",0,87.25,
      Grade.Istimewa,SampleStatus.SudahDinilai,"12 Mar",
      "Koperasi Gayo Wine","Sigarar Utang","1.750","2024-25","12 Mar 2025",350,100,10.8,0.52,"Medium - Agtron 58",8),
    BatchSample("b2","BATCH-2408","Lintong Nihuta","Sumatera Utara","Sumatera Utara","Giling basah",3,84.50,
      Grade.SangatBaik,SampleStatus.SudahDinilai,"11 Mar",
      "UD Lintong Jaya","Sidikalang","1.500","2024-25","11 Mar 2025",320,100,11.2,0.54,"Medium - Agtron 58",7),
    BatchSample("b3","BATCH-2407","Toraja Sapan","Sulawesi Selatan","Sulawesi Selatan","Basah",1,89.75,
      Grade.Istimewa,SampleStatus.Ditinjau,"11 Mar",
      "Koperasi Toraja Melo","Typica","1.800","2024-25","11 Mar 2025",340,100,10.5,0.50,"Light - Agtron 65",10),
    BatchSample("b4","BATCH-2406","Kintamani Natural","Bali","Bali","Natural",0,90.50,
      Grade.LuarBiasa,SampleStatus.SudahDinilai,"10 Mar",
      "Subak Abian Bali","Kintamani","1.600","2024-25","10 Mar 2025",360,100,10.2,0.49,"Light - Agtron 68",12),
    BatchSample("b5","BATCH-2405","Java Preanger","Jawa Barat","Jawa Barat","Semi basah",14,76.00,
      Grade.Premium,SampleStatus.Ditandai,"09 Mar",
      "PTPN VIII","Typica","1.400","2024-25","09 Mar 2025",310,100,11.8,0.57,"Medium - Agtron 55",6),
    BatchSample("b6","BATCH-2404","Flores Bajawa","Nusa Tenggara Timur","NTT","Madu",2,82.25,
      Grade.SangatBaik,SampleStatus.SudahDinilai,"08 Mar",
      "Yayasan Bajawa","Typica","1.200","2024-25","08 Mar 2025",330,100,10.9,0.53,"Medium - Agtron 60",8),
    BatchSample("b7","BATCH-2403","Arfak Peaberry","Papua Barat","Papua Barat","Basah",6,78.75,
      Grade.Premium,SampleStatus.Ditinjau,"07 Mar",
      "Koperasi Arfak","Typica","2.100","2024-25","07 Mar 2025",280,100,11.5,0.56,"Medium - Agtron 58",9)
  )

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
  def totalFullEquiv: Double    = accumDefectEquiv(fullDefects.toList)
  def totalPartialEquiv: Double = accumDefectEquiv(partialDefects.toList)
  def totalDefectEquiv: Double  = totalFullEquiv + totalPartialEquiv

  // Kalkulasi skor menggunakan PURE FUNCTION dari ScoreCalc
  def scoreCutEstimate: Double = ScoreCalc.scoreCut(totalDefectEquiv)
  def cuppingSubtotal: Double  = ScoreCalc.cuppingSubtotal(cuppingAttrs.toSeq)
  def finalScore: Double       = ScoreCalc.finalScore(cuppingSubtotal, scoreCutEstimate)

  // Stat card — menggunakan lambda isHighDefect dan applyFilter (HOF)
  def specialtyCount: Int = applyFilter(_.score >= 80).length
  def flagCount: Int      = applyFilter(isHighDefect).length          // pakai lambda
  def avgScore: Double    =
    if samples.isEmpty then 0.0 else samples.map(_.score).sum / samples.length
