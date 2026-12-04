// State global aplikasi. Data domain immutable; satu-satunya titik mutasi adalah var di object ini
// (state UI dan peta hasil penilaian per batch). Perhitungan dilakukan oleh GradingLogic (murni).

enum Page:                                     // halaman yang bisa aktif
  case Dashboard, SampelBaru, Cacat, Cupping, Laporan

object AppState:

  // ── Navigasi & UI ──────────────────────────────────────────────────────
  var currentPage: Page          = Page.Dashboard
  var selectedBatchId: Option[String] = None   // batch yang sedang dibuka
  var filterTab: String          = "semua"      // tab filter aktif di dashboard
  var searchQuery: String        = ""           // teks pencarian dashboard

  // ── Data cacat — definisi immutable; jumlah temuan disimpan di Assessment ──
  val fullDefects: List[DefectEntry] = List(  // Kategori 1, ekuivalen 1.0 per temuan
    DefectEntry("Biji hitam",              "Biji hitam atau cokelat gelap",    1.0, true),
    DefectEntry("Biji asam",               "Aroma cuka atau fermentasi",       1.0, true),
    DefectEntry("Kerusakan jamur",         "Jamur terlihat atau aroma apek",   1.0, true),
    DefectEntry("Benda asing",             "Batu, ranting, kaca",              1.0, true),
    DefectEntry("Serangan serangga berat", "Tiga lubang atau lebih",           1.0, true)
  )

  val partialDefects: List[DefectEntry] = List( // Kategori 2, ekuivalen 0.2 per temuan
    DefectEntry("Biji muda",                "Pucat, tipis, tanpa celah",         0.2, false),
    DefectEntry("Pecah / terkelupas",       "Pecahan di bawah setengah biji",    0.2, false),
    DefectEntry("Kulit tanduk",             "Kulit masih menempel",              0.2, false),
    DefectEntry("Biji terapung",            "Ringan, pucat, massa rendah",       0.2, false),
    DefectEntry("Biji pucat",               "Warna pucat dan pudar",             0.2, false),
    DefectEntry("Luka pulper",              "Bekas luka cakram pulper",          0.2, false),
    DefectEntry("Serangan serangga ringan", "Hanya satu atau dua lubang",        0.2, false)
  )

  // ── Atribut cupping SCA 2004 — definisi immutable; skor disimpan di Assessment ──
  val cuppingAttrs: List[CuppingAttribute] = List(
    CuppingAttribute("Fragrance",  "Aroma kering dan basah",         false),
    CuppingAttribute("Flavor",     "Rasa gabungan dan retronasal",   false),
    CuppingAttribute("Aftertaste", "Panjang dan mutu akhir rasa",    false),
    CuppingAttribute("Acidity",    "Kecerahan dan kelancaran",       false),
    CuppingAttribute("Body",       "Bobot dan tekstur di mulut",     false),
    CuppingAttribute("Balance",    "Harmoni antar atribut",          false),
    CuppingAttribute("Uniformity", "2 poin per cangkir identik",     true),
    CuppingAttribute("Clean cup",  "Bebas off-flavour",              true),
    CuppingAttribute("Sweetness",  "Rasa manis di tiap cangkir",     true),
    CuppingAttribute("Overall",    "Penilaian holistik cupper",      false)
  )

  // Nilai awal penilaian (seed) untuk batch yang belum pernah diedit
  private val defaultCuppingScores: Map[String, Double] = Map(
    "Fragrance" -> 8.5, "Flavor" -> 8.75, "Aftertaste" -> 8.25, "Acidity" -> 8.5, "Body" -> 8.25,
    "Balance" -> 8.5, "Uniformity" -> 10.0, "Clean cup" -> 10.0, "Sweetness" -> 10.0, "Overall" -> 8.75
  )
  private val defaultFlavorNotes: Set[String] = Set("melati", "jeruk siam", "gula aren")
  private val defaultNotes: String =
    "Aroma melati dan jeruk siam pada kerak kering. Cangkir bersih dan seragam di kelima cangkir; " +
    "manis gula aren membawa akhir rasa. Sedikit astringen pada aftertaste cangkir 3, selebihnya seimbang."

  // ── Data sampel (seed data — dalam produksi diganti API) ───────────────
  val samples: List[BatchSample] = List(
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

  // ── Hasil penilaian per batch (Map immutable di dalam satu var) ────────
  private var assessments: Map[String, Assessment] = Map.empty

  def selectedBatch: Option[BatchSample] =
    selectedBatchId.flatMap(id => samples.find(_.id == id))

  def currentBatchId: String = selectedBatchId.getOrElse(samples.head.id)

  def currentAssessment: Assessment =
    assessments.getOrElse(currentBatchId,
      Assessment(currentBatchId, Map.empty, defaultCuppingScores, defaultFlavorNotes, defaultNotes))

  def updateAssessment(f: Assessment => Assessment): Unit =   // f menerima nilai lama, mengembalikan nilai baru
    assessments = assessments.updated(currentBatchId, f(currentAssessment))

  // ── Nilai turunan — hanya membaca state lalu mendelegasikan ke GradingLogic ──
  private def allDefects: List[DefectEntry] = fullDefects ++ partialDefects

  def totalFullEquiv: Double    = GradingLogic.sumEquivalent(fullDefects, currentAssessment.defectCounts)
  def totalPartialEquiv: Double = GradingLogic.sumEquivalent(partialDefects, currentAssessment.defectCounts)
  def totalDefectEquiv: Double  = totalFullEquiv + totalPartialEquiv
  def scoreCutEstimate: Double  = GradingLogic.scoreCut(totalDefectEquiv)
  def cuppingSubtotal: Double   = GradingLogic.cuppingSubtotal(cuppingAttrs, currentAssessment.cuppingScores)
  def finalScore: Double        = GradingLogic.finalScore(cuppingSubtotal, scoreCutEstimate)

  def activeDefectTags: List[(String, Int)] =
    GradingLogic.activeDefectTags(allDefects, currentAssessment.defectCounts)

  // Daftar batch dengan skor/grade terbaru: batch yang sudah dinilai di sesi ini memakai hasil Assessment
  def liveSamples: List[BatchSample] =
    samples.map(s => assessments.get(s.id).fold(s)(a => GradingLogic.evaluate(s, a, allDefects, cuppingAttrs)))

  def filteredSamples: List[BatchSample] = GradingLogic.filterSamples(liveSamples, filterTab, searchQuery)
  def specialtyCount: Int = GradingLogic.specialtyCount(liveSamples)
  def flagCount: Int      = GradingLogic.flagCount(liveSamples)
  def avgScore: Double    = GradingLogic.avgScore(liveSamples)
