// Layer persistensi — SQLite di browser via sql.js (WASM).
// Database hidup di memori saat app berjalan; di-persist ke localStorage
// dalam format base64 (key: grademaster.sqlite.b64) agar bertahan antar-reload.
//
// LETAK DATABASE:
//   Bukan file di disk — tersimpan di localStorage browser.
//   Untuk mengambil file .sqlite-nya: login sebagai admin → Kelola Akun
//   → tombol "Unduh database (.sqlite)".
//   File bisa dibuka di DB Browser for SQLite atau sqlite3 CLI.

package model

import scala.scalajs.js
import scala.scalajs.js.Dynamic.{global => g}
import org.scalajs.dom

object Database:

  private val StorageKey = "grademaster.sqlite.b64"

  private var sqlModule: js.Dynamic = null
  private var db: js.Dynamic        = null
  private var ready: Boolean        = false

  def isReady: Boolean = ready

  // ── Init: muat WASM lalu buka/buat database ───────────────────────────
  def init(onReady: () => Unit, onError: String => Unit): Unit =
    // locateFile mengarah ke ./sqljs/ relatif terhadap index.html
    val cfg = js.Dynamic.literal(
      locateFile = (file: String) => "./sqljs/" + file
    )
    // Fungsi global di sql-wasm.js bernama initSqlJs, bukan SQL
    val promise = g.initSqlJs(cfg)
    val ok:  js.Function1[js.Dynamic, Unit] = (mod: js.Dynamic) =>
      sqlModule = mod
      open()
      onReady()
    val bad: js.Function1[js.Any, Unit] = (err: js.Any) =>
      onError(if js.typeOf(err) == "string" then err.asInstanceOf[String]
              else js.JSON.stringify(err.asInstanceOf[js.Any]).toString)
    promise.`then`(ok, bad)

  // ── Buka DB dari localStorage atau buat baru ──────────────────────────
  private def open(): Unit =
    var restored = false
    val saved = dom.window.localStorage.getItem(StorageKey)
    if saved != null && saved.nonEmpty then
      try
        val binary = g.atob(saved)
        val len    = binary.length.asInstanceOf[Int]
        val u8     = js.Dynamic.newInstance(g.Uint8Array)(len)
        var i = 0
        while i < len do
          u8.asInstanceOf[js.Dynamic].updateDynamic(i.toString)(
            binary.asInstanceOf[js.Dynamic].charCodeAt(i))
          i += 1
        db = js.Dynamic.newInstance(sqlModule.Database)(u8)
        restored = true
      catch case e: Throwable =>
        dom.console.warn("GradeMaster: gagal restore DB, membuat baru. " + e.getMessage)
    if !restored then
      db = js.Dynamic.newInstance(sqlModule.Database)()
    migrate()
    seedIfEmpty()
    save()
    ready = true

  // ── DDL ───────────────────────────────────────────────────────────────
  private def migrate(): Unit =
    exec("""CREATE TABLE IF NOT EXISTS users(
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      name TEXT NOT NULL,
      email TEXT NOT NULL UNIQUE,
      password TEXT NOT NULL,
      role TEXT NOT NULL DEFAULT 'qgrader',
      lab TEXT NOT NULL DEFAULT '',
      initials TEXT NOT NULL DEFAULT '?')""")

    exec("""CREATE TABLE IF NOT EXISTS samples(
      id TEXT PRIMARY KEY,
      batch_code TEXT, lot_name TEXT, origin TEXT, province TEXT,
      process TEXT, defect_count INTEGER DEFAULT 0, score REAL DEFAULT 0,
      grade TEXT DEFAULT 'Komersial', status TEXT DEFAULT 'PerluDinilai',
      date TEXT, producer TEXT, variety TEXT, altitude TEXT,
      harvest_season TEXT, arrival_date TEXT,
      weight REAL DEFAULT 0, sample_size INTEGER DEFAULT 100,
      moisture REAL DEFAULT 0, water_activity REAL DEFAULT 0,
      roast_level TEXT, rest_days INTEGER DEFAULT 0,
      cupping_notes TEXT DEFAULT '', flavor_notes TEXT DEFAULT '')""")

    exec("""CREATE TABLE IF NOT EXISTS defect_counts(
      sample_id TEXT NOT NULL,
      name TEXT NOT NULL,
      count INTEGER NOT NULL DEFAULT 0,
      PRIMARY KEY(sample_id, name))""")

    exec("""CREATE TABLE IF NOT EXISTS cupping_scores(
      sample_id TEXT NOT NULL,
      attr TEXT NOT NULL,
      score REAL NOT NULL DEFAULT 0,
      PRIMARY KEY(sample_id, attr))""")

  // ── Seed: akun demo + 7 sampel awal (hanya jika tabel kosong) ─────────
  private def seedIfEmpty(): Unit =
    if rowCount("users") == 0 then
      exec(ins("users","name,email,password,role,lab,initials",
        "'Aulia Rahman','aulia@grademaster.id','grademaster2025','qgrader','Lab 02','AR'"))
      exec(ins("users","name,email,password,role,lab,initials",
        "'Administrator','admin@grademaster.id','admin2025','admin','Lab 01','AD'"))

    if rowCount("samples") == 0 then
      seedSamples()

  private def seedSamples(): Unit =
    // (id, kode, lot, asal, prov, proses, cacat, skor, grade, status, tgl,
    //  produsen, varietas, ketinggian, panen, kedatangan,
    //  berat, kadar_air, aktivitas_air, sangrai, istirahat)
    case class S(id:String, code:String, lot:String, origin:String, prov:String,
                 proc:String, dc:Int, score:Double, grade:String, status:String,
                 date:String, prod:String, vari:String, alt:String, harv:String,
                 arr:String, w:Double, mo:Double, wa:Double, roast:String, rest:Int)

    val rows = Seq(
      S("b1","BATCH-2409","Gayo Wine Lot 14","Gayo, Aceh","Aceh",
        "Basah",0,87.25,"Istimewa","SudahDinilai","12 Mar",
        "Koperasi Gayo Wine","Sigarar Utang","1750","2024-25","12 Mar 2025",
        350.0,10.8,0.52,"Medium - Agtron 58",8),
      S("b2","BATCH-2408","Lintong Nihuta","Sumatera Utara","Sumatera Utara",
        "Giling basah",3,84.50,"SangatBaik","SudahDinilai","11 Mar",
        "UD Lintong Jaya","Sidikalang","1500","2024-25","11 Mar 2025",
        320.0,11.2,0.54,"Medium - Agtron 58",7),
      S("b3","BATCH-2407","Toraja Sapan","Sulawesi Selatan","Sulawesi Selatan",
        "Basah",1,89.75,"Istimewa","Ditinjau","11 Mar",
        "Koperasi Toraja Melo","Typica","1800","2024-25","11 Mar 2025",
        340.0,10.5,0.50,"Light - Agtron 65",10),
      S("b4","BATCH-2406","Kintamani Natural","Bali","Bali",
        "Natural",0,90.50,"LuarBiasa","SudahDinilai","10 Mar",
        "Subak Abian Bali","Kintamani","1600","2024-25","10 Mar 2025",
        360.0,10.2,0.49,"Light - Agtron 68",12),
      S("b5","BATCH-2405","Java Preanger","Jawa Barat","Jawa Barat",
        "Semi basah",14,76.00,"Premium","Ditandai","09 Mar",
        "PTPN VIII","Typica","1400","2024-25","09 Mar 2025",
        310.0,11.8,0.57,"Medium - Agtron 55",6),
      S("b6","BATCH-2404","Flores Bajawa","Nusa Tenggara Timur","NTT",
        "Madu",2,82.25,"SangatBaik","SudahDinilai","08 Mar",
        "Yayasan Bajawa","Typica","1200","2024-25","08 Mar 2025",
        330.0,10.9,0.53,"Medium - Agtron 60",8),
      S("b7","BATCH-2403","Arfak Peaberry","Papua Barat","Papua Barat",
        "Basah",6,78.75,"Premium","Ditinjau","07 Mar",
        "Koperasi Arfak","Typica","2100","2024-25","07 Mar 2025",
        280.0,11.5,0.56,"Medium - Agtron 58",9)
    )

    for s <- rows do
      val vals =
        s"'${s.id}','${s.code}','${esc(s.lot)}','${esc(s.origin)}'," +
        s"'${esc(s.prov)}','${s.proc}',${s.dc},${s.score}," +
        s"'${s.grade}','${s.status}','${s.date}'," +
        s"'${esc(s.prod)}','${s.vari}','${s.alt}'," +
        s"'${s.harv}','${s.arr}',${s.w},100,${s.mo},${s.wa}," +
        s"'${esc(s.roast)}',${s.rest},'',''"
      exec(ins("samples",
        "id,batch_code,lot_name,origin,province,process,defect_count,score," +
        "grade,status,date,producer,variety,altitude,harvest_season,arrival_date," +
        "weight,sample_size,moisture,water_activity,roast_level,rest_days," +
        "cupping_notes,flavor_notes", vals))

  // ── Helpers SQL ───────────────────────────────────────────────────────
  private def ins(table: String, cols: String, vals: String): String =
    s"INSERT OR IGNORE INTO $table($cols) VALUES($vals)"

  private def rowCount(table: String): Int =
    select(s"SELECT COUNT(*) AS c FROM $table")
      .headOption.flatMap(_.get("c")).flatMap(_.toDoubleOption).map(_.toInt).getOrElse(0)

  private def esc(s: String): String =
    if s == null then "" else s.replace("'", "''")

  private def exec(sql: String): Unit =
    if db != null then
      try db.run(sql)
      catch case e: Throwable =>
        dom.console.warn(s"GradeMaster SQL error: ${e.getMessage}\n$sql")

  // Alias untuk tetap kompatibel dengan kode lain yang memanggil run()
  private def run(sql: String): Unit = exec(sql)

  // ── SELECT ────────────────────────────────────────────────────────────
  def select(sql: String): List[Map[String, String]] =
    if db == null then return Nil
    try
      val res  = db.exec(sql).asInstanceOf[js.Array[js.Dynamic]]
      if res.length == 0 then return Nil
      val r    = res(0)
      val cols = r.columns.asInstanceOf[js.Array[String]]
      val vals = r.values.asInstanceOf[js.Array[js.Array[js.Any]]]
      val out  = List.newBuilder[Map[String, String]]
      var ri = 0
      while ri < vals.length do
        var m  = Map[String, String]()
        val row = vals(ri)
        var ci = 0
        while ci < cols.length do
          val v = row(ci)
          m += cols(ci) -> (if v == null || js.isUndefined(v) then "" else String.valueOf(v))
          ci += 1
        out += m
        ri += 1
      out.result()
    catch case e: Throwable =>
      dom.console.warn(s"GradeMaster SELECT error: ${e.getMessage}\n$sql")
      Nil

  // ── CRUD users ────────────────────────────────────────────────────────
  def findUser(email: String): Option[Map[String, String]] =
    select(s"SELECT * FROM users WHERE lower(email)='${esc(email.trim.toLowerCase)}' LIMIT 1").headOption

  def listUsers(): List[Map[String, String]] =
    select("SELECT * FROM users ORDER BY id")

  def addUser(name: String, email: String, password: String,
              role: String, lab: String, initials: String): Boolean =
    val mail = email.trim.toLowerCase
    if name.trim.isEmpty || mail.isEmpty || password.isEmpty then return false
    if findUser(mail).isDefined then return false
    exec(s"INSERT INTO users(name,email,password,role,lab,initials) VALUES(" +
         s"'${esc(name.trim)}','${esc(mail)}','${esc(password)}'," +
         s"'${esc(role)}','${esc(lab.trim)}','${esc(initials)}')")
    save(); true

  def deleteUser(email: String): Unit =
    exec(s"DELETE FROM users WHERE lower(email)='${esc(email.trim.toLowerCase)}'")
    save()

  def countAdmins(): Int =
    select("SELECT COUNT(*) AS c FROM users WHERE role='admin'")
      .headOption.flatMap(_.get("c")).flatMap(_.toDoubleOption).map(_.toInt).getOrElse(0)

  // ── CRUD samples ──────────────────────────────────────────────────────
  private def rowToSample(m: Map[String, String]): BatchSample =
    def d(k: String) = m.getOrElse(k,"0").toDoubleOption.getOrElse(0.0)
    def i(k: String) = d(k).toInt
    def s(k: String) = m.getOrElse(k,"")
    def gradeOf(v: String): Grade =
      try Grade.valueOf(v) catch case _: Throwable => Grade.Komersial
    def statusOf(v: String): SampleStatus =
      try SampleStatus.valueOf(v) catch case _: Throwable => SampleStatus.PerluDinilai
    BatchSample(
      id = s("id"), batchCode = s("batch_code"), lotName = s("lot_name"),
      origin = s("origin"), province = s("province"), process = s("process"),
      defectCount = i("defect_count"), score = d("score"),
      grade = gradeOf(s("grade")), status = statusOf(s("status")),
      date = s("date"), producer = s("producer"), variety = s("variety"),
      altitude = s("altitude"), harvestSeason = s("harvest_season"),
      arrivalDate = s("arrival_date"), weight = d("weight"),
      sampleSize = i("sample_size"), moisture = d("moisture"),
      waterActivity = d("water_activity"), roastLevel = s("roast_level"),
      restDays = i("rest_days"), cuppingNotes = s("cupping_notes"),
      flavorNotes = s("flavor_notes"))

  def loadSamples(): Array[BatchSample] =
    select("SELECT * FROM samples ORDER BY date DESC, batch_code DESC")
      .map(rowToSample).toArray

  def upsertSample(s: BatchSample): Unit =
    exec("INSERT OR REPLACE INTO samples(" +
         "id,batch_code,lot_name,origin,province,process,defect_count,score," +
         "grade,status,date,producer,variety,altitude,harvest_season,arrival_date," +
         "weight,sample_size,moisture,water_activity,roast_level,rest_days," +
         "cupping_notes,flavor_notes) VALUES(" +
         s"'${esc(s.id)}','${esc(s.batchCode)}','${esc(s.lotName)}'," +
         s"'${esc(s.origin)}','${esc(s.province)}','${esc(s.process)}'," +
         s"${s.defectCount},${s.score},'${s.grade}','${s.status}'," +
         s"'${esc(s.date)}','${esc(s.producer)}','${esc(s.variety)}'," +
         s"'${esc(s.altitude)}','${esc(s.harvestSeason)}','${esc(s.arrivalDate)}'," +
         s"${s.weight},${s.sampleSize},${s.moisture},${s.waterActivity}," +
         s"'${esc(s.roastLevel)}',${s.restDays},'${esc(s.cuppingNotes)}'," +
         s"'${esc(s.flavorNotes)}')")
    save()

  def updateSampleScore(id: String, score: Double, gradeName: String, statusName: String): Unit =
    exec(s"UPDATE samples SET score=$score,grade='${esc(gradeName)}'," +
         s"status='${esc(statusName)}' WHERE id='${esc(id)}'")
    save()

  def updateNotes(id: String, flavorNotes: String, cuppingNotes: String): Unit =
    exec(s"UPDATE samples SET flavor_notes='${esc(flavorNotes)}'," +
         s"cupping_notes='${esc(cuppingNotes)}' WHERE id='${esc(id)}'")
    save()

  // ── CRUD defect_counts ────────────────────────────────────────────────
  def saveDefect(batchId: String, name: String, count: Int): Unit =
    exec(s"INSERT OR REPLACE INTO defect_counts(sample_id,name,count) VALUES(" +
         s"'${esc(batchId)}','${esc(name)}',$count)")
    save()

  def clearDefects(batchId: String): Unit =
    exec(s"DELETE FROM defect_counts WHERE sample_id='${esc(batchId)}'")
    save()

  def loadDefectCounts(batchId: String): Map[String, Int] =
    select(s"SELECT name,count FROM defect_counts WHERE sample_id='${esc(batchId)}'")
      .map(r => r.getOrElse("name","") -> r.getOrElse("count","0").toDoubleOption.map(_.toInt).getOrElse(0))
      .toMap

  // ── CRUD cupping_scores ───────────────────────────────────────────────
  def saveCupping(batchId: String, attr: String, score: Double): Unit =
    exec(s"INSERT OR REPLACE INTO cupping_scores(sample_id,attr,score) VALUES(" +
         s"'${esc(batchId)}','${esc(attr)}',$score)")
    save()

  def clearCupping(batchId: String): Unit =
    exec(s"DELETE FROM cupping_scores WHERE sample_id='${esc(batchId)}'")
    save()

  def loadCuppingScores(batchId: String): Map[String, Double] =
    select(s"SELECT attr,score FROM cupping_scores WHERE sample_id='${esc(batchId)}'")
      .map(r => r.getOrElse("attr","") -> r.getOrElse("score","0").toDoubleOption.getOrElse(0.0))
      .toMap

  // ── Persist ke localStorage ───────────────────────────────────────────
  def save(): Unit =
    if db == null then return
    try
      val exported = db.`export`()
      // Konversi Uint8Array → binary string dengan TextDecoder tidak tersedia
      // untuk binary; gunakan reduce chunk-by-chunk lewat apply js.Array
      val u8   = exported.asInstanceOf[js.Array[Int]]
      val len  = u8.length.asInstanceOf[Int]
      // Bangun binary string chunk 1 KB sekaligus untuk menghindari stack overflow
      val chunkSize = 1024
      val chunks = js.Array[String]()
      var i = 0
      while i < len do
        val end   = math.min(i + chunkSize, len)
        val slice = u8.asInstanceOf[js.Dynamic].slice(i, end)
          .asInstanceOf[js.Array[Int]]
        chunks.push(
          g.String.asInstanceOf[js.Dynamic]
            .fromCharCode.apply(null, slice).asInstanceOf[String])
        i += chunkSize
      dom.window.localStorage.setItem(StorageKey,
        g.btoa(chunks.join("")).asInstanceOf[String])
    catch case e: Throwable =>
      dom.console.warn("GradeMaster: gagal simpan DB ke localStorage: " + e.getMessage)

  // ── Unduh untuk inspeksi eksternal ────────────────────────────────────
  def downloadSqlite(fileName: String = "grademaster.sqlite"): Unit =
    if db == null then return
    val u8   = db.`export`()
    val blob = js.Dynamic.newInstance(g.Blob)(
      js.Array[js.Any](u8),
      js.Dynamic.literal(`type` = "application/octet-stream"))
    triggerDownload(blob, fileName)

  def downloadSqlDump(fileName: String = "grademaster-dump.sql"): Unit =
    val sb = new StringBuilder
    sb ++= "-- GradeMaster · Dump SQLite\n\n"
    for table <- Seq("users","samples","defect_counts","cupping_scores") do
      sb ++= s"-- $table\n"
      select(s"SELECT * FROM $table").foreach { row =>
        val cols = row.keys.mkString(",")
        val vals = row.values.map(v => s"'${esc(v)}'").mkString(",")
        sb ++= s"INSERT INTO $table($cols) VALUES($vals);\n"
      }
      sb ++= "\n"
    val blob = js.Dynamic.newInstance(g.Blob)(
      js.Array[js.Any](sb.result()),
      js.Dynamic.literal(`type` = "text/plain"))
    triggerDownload(blob, fileName)

  private def triggerDownload(blob: js.Dynamic, fileName: String): Unit =
    val url = g.URL.createObjectURL(blob).asInstanceOf[String]
    val a   = dom.document.createElement("a").asInstanceOf[dom.HTMLAnchorElement]
    a.href  = url
    a.setAttribute("download", fileName)
    dom.document.body.appendChild(a)
    a.click()
    dom.document.body.removeChild(a)
    g.URL.revokeObjectURL(url)
