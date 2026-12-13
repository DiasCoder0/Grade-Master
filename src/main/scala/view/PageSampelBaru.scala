// Form pencatatan identitas & persiapan sampel — field terikat BatchSample.
// Tombol utama menyimpan batch ke SQLite (insert/update) lalu lanjut ke halaman cacat.

package view

import model.*
import view.Components.*
import org.scalajs.dom
import org.scalajs.dom.{document, Element, HTMLInputElement, HTMLSelectElement}
import scala.scalajs.js

object PageSampelBaru:

  // Referensi input — diisi saat render, dipakai saat menyimpan
  private var inCode, inProducer, inOrigin, inAltitude,
                 inHarvest, inArrival, inWeight, inMoisture,
                 inActivity, inRest: Option[HTMLInputElement] = None
  private var selVariety, selProcess, selRoast: Option[HTMLSelectElement] = None

  private val months = Seq("Jan","Feb","Mar","Apr","Mei","Jun",
                          "Jul","Agu","Sep","Okt","Nov","Des")

  def render(onNavigate: Page => Unit): Element =
    val page = div("page-content")
    page.appendChild(pageHeader("Pencatatan sample"))
    val layout = div("form-layout")
    layout.appendChild(renderFormMain())
    layout.appendChild(renderSidePanel(onNavigate))
    page.appendChild(layout)
    page

  // ── Bagian utama: dua section form ──────────────────────────────────────
  private def renderFormMain(): Element =
    prefill()                                    // isi field dari batch terpilih (bila ada)
    val main = div("form-main")
    main.appendChild(renderIdentitas())
    main.appendChild(renderPersiapan())
    main

  // Isi semua input dengan data batch yang sedang dipilih dari SQLite
  private def prefill(): Unit =
    val b = AppState.selectedBatch
    inCode      = Some(mkInput(AppState.selectedBatch.map(_.batchCode).getOrElse("")))
    inProducer  = Some(mkInput(b.map(_.producer).getOrElse("")))
    inOrigin    = Some(mkInput(b.map(_.origin).getOrElse("")))
    inAltitude  = Some(mkInput(b.map(_.altitude).getOrElse("")))
    inHarvest   = Some(mkInput(b.map(_.harvestSeason).getOrElse("")))
    inArrival   = Some(mkInput(b.map(_.arrivalDate).getOrElse("")))
    inWeight    = Some(mkInput(b.map(s => f"${s.weight}%.0f").getOrElse("")))
    inMoisture  = Some(mkInput(b.map(s => f"${s.moisture}%.1f").getOrElse("")))
    inActivity  = Some(mkInput(b.map(s => f"${s.waterActivity}%.2f").getOrElse("")))
    inRest      = Some(mkInput(b.map(s => s.restDays.toString).getOrElse("")))
    selVariety  = Some(mkSelect(varietyOptions, b.map(_.variety).getOrElse("")))
    selProcess   = Some(mkSelect(processOptions, b.map(_.process).getOrElse("")))
    selRoast     = Some(mkSelect(roastOptions,   b.map(_.roastLevel).getOrElse("")))

  private val varietyOptions = Seq("Sigarar Utang", "Typica", "Bourbon", "Lainnya")
  private val processOptions = Seq("Basah", "Natural", "Madu", "Giling basah", "Semi basah")
  private val roastOptions   = Seq("Light - Agtron 65", "Light - Agtron 68",
    "Medium - Agtron 58", "Medium - Agtron 55", "Medium - Agtron 60")

  private def mkInput(value: String): HTMLInputElement =
    val inp = document.createElement("input").asInstanceOf[HTMLInputElement]
    inp.setAttribute("class", "form-input")
    inp.value = value
    inp

  private def mkSelect(options: Seq[String], selected: String): HTMLSelectElement =
    val sel = document.createElement("select").asInstanceOf[HTMLSelectElement]
    sel.setAttribute("class", "form-select")
    val placeholder = document.createElement("option")
    placeholder.textContent = "— Pilih —"
    placeholder.setAttribute("value", "")
    sel.appendChild(placeholder)
    for opt <- options do
      val o = document.createElement("option"); o.textContent = opt
      o.setAttribute("value", opt)
      sel.appendChild(o)
    // pilih nilai tersimpan bila ada di daftar opsi
    if options.contains(selected) then sel.value = selected
    sel

  private def textField(label: String, input: HTMLInputElement,
                         highlighted: Boolean = false): Element =
    val f = div("form-field")
    if highlighted then input.classList.add("highlighted")
    f.appendChild(el("label", "form-label", label))
    f.appendChild(input); f

  private def selectField(label: String, sel: HTMLSelectElement): Element =
    val f    = div("form-field")
    val wrap = div("form-select-wrap")
    wrap.appendChild(sel)
    f.appendChild(el("label", "form-label", label))
    f.appendChild(wrap); f

  private def renderIdentitas(): Element =
    val sec = div("form-section")
    val hdr = div("form-section-header")
    hdr.appendChild(el("h2", "form-section-title", "Identitas sampel"))
    hdr.appendChild(span("form-section-hint", "Sesuai tiket lot"))
    sec.appendChild(hdr)

    val grid = div("form-grid")
    grid.appendChild(textField("Kode Sampel",      inCode.orNull, highlighted = true))
    grid.appendChild(textField("Produsen / Kebun",  inProducer.orNull))
    grid.appendChild(textField("Asal Daerah",       inOrigin.orNull))
    grid.appendChild(textField("Ketinggian (MDPL)", inAltitude.orNull))
    grid.appendChild(selectField("Varietas",        selVariety.orNull))
    grid.appendChild(selectField("Proses",          selProcess.orNull))
    grid.appendChild(textField("Musim Panen",       inHarvest.orNull))
    grid.appendChild(textField("Tanggal Datang",    inArrival.orNull))
    sec.appendChild(grid); sec

  private def renderPersiapan(): Element =
    val sec = div("form-section")
    val hdr = div("form-section-header")
    hdr.appendChild(el("h2", "form-section-title", "Persiapan & kadar air"))
    hdr.appendChild(span("form-section-hint", "Sampel dinilai per 100 g"))
    sec.appendChild(hdr)

    val grid = div("form-grid")
    grid.appendChild(textField("Berat (g)",                  inWeight.orNull))
    grid.appendChild(textField("Kadar Air (%)",               inMoisture.orNull))
    grid.appendChild(textField("Aktivitas Air",               inActivity.orNull))
    grid.appendChild(selectField("Tingkat Sangrai",           selRoast.orNull))
    grid.appendChild(textField("Istirahat Sebelum Cicip (Hari)", inRest.orNull))

    val info = div("form-info-box")
    info.setAttribute("style", "grid-column: 1 / -1")
    info.appendChild(span("form-info-icon", "\u24d8"))
    info.appendChild(document.createTextNode(
      " Penghitungan cacat memakai subsampel hijau 100 g. " +
      "Berat temuan diskalakan kembali ke 100 g saat sistem menghitung ekuivalensi cacat penuh."))
    grid.appendChild(info)
    sec.appendChild(grid); sec

  // ── Panel kanan: info sesi + tombol simpan ──────────────────────────────
  private def renderSidePanel(onNavigate: Page => Unit): Element =
    val panel = div("form-sidebar-panel")
    val block = div("session-info-block")

    val user = AuthState.currentUser.getOrElse(UserProfile("—", "—", Role.QGrader, "—", "?"))
    val isNew = AppState.selectedBatch.isEmpty

    def infoRow(key: String, value: String): Element =
      val row = div("session-info-row")
      row.appendChild(span("session-info-key", key))
      row.appendChild(span("session-info-val", value))
      row

    block.appendChild(infoRow("Mode",          if isNew then "Sampel baru" else "Edit batch terpilih"))
    block.appendChild(infoRow("Cupper",        user.name))
    block.appendChild(infoRow("Protokol",      "SCA 2004"))
    block.appendChild(infoRow("Cangkir",       "5 cangkir per sampel"))
    block.appendChild(infoRow("Tanggal Sesi",  todayLabel()))
    panel.appendChild(block)

    val btn = el("button", "btn-primary")
    btn.innerHTML = "Simpan &amp; identifikasi cacat &rarr;"
    btn.addEventListener("click", (_: dom.MouseEvent) => saveAndContinue(onNavigate))
    panel.appendChild(btn)

    panel

  private def todayLabel(): String =
    val d = new js.Date()
    s"${d.getDate()} ${months.apply(d.getMonth().toInt)} ${d.getFullYear().toInt}"

  // ── Simpan batch ke SQLite lalu lanjut ke alur penilaian ──────────────────
  private def saveAndContinue(onNavigate: Page => Unit): Unit =
    val existing = AppState.selectedBatch

    val id    = existing.map(_.id)
      .getOrElse("b" + new js.Date().getTime().toLong.toString)
    val code  = inCode.map(_.value.trim).filter(_.nonEmpty).getOrElse("BATCH-BARU")
    val prod  = inProducer.map(_.value.trim).getOrElse("")
    val orig  = inOrigin.map(_.value.trim).getOrElse("")
    val lotNm = if prod.nonEmpty then prod else code
    val vari  = selVariety.map(_.value).getOrElse("")
    val proc  = selProcess.map(_.value).getOrElse("")
    val roast = selRoast.map(_.value).getOrElse("")

    def num(inp: Option[HTMLInputElement], default: Double): Double =
      inp.flatMap(_.value.trim.toDoubleOption).getOrElse(default)

    val prevScore   = existing.map(_.score).getOrElse(0.0)
    val prevDefects = existing.map(_.defectCount).getOrElse(0)

    val sample = BatchSample(
      id            = id,
      batchCode     = code,
      lotName       = lotNm,
      origin        = orig,
      province      = orig,
      process       = proc,
      defectCount   = prevDefects,
      score         = prevScore,
      grade         = Grade.fromScore(prevScore),
      status        = existing.map(_.status).getOrElse(SampleStatus.PerluDinilai),
      date          = existing.map(_.date).getOrElse(todayLabel()),
      producer      = prod,
      variety       = vari,
      altitude      = inAltitude.map(_.value.trim).getOrElse(""),
      harvestSeason = inHarvest.map(_.value.trim).getOrElse(""),
      arrivalDate   = inArrival.map(_.value.trim).getOrElse(""),
      weight        = num(inWeight, 0.0),
      sampleSize    = 100,
      moisture      = num(inMoisture, 0.0),
      waterActivity = num(inActivity, 0.0),
      roastLevel    = roast,
      restDays      = num(inRest, 0.0).toInt,
      cuppingNotes  = existing.map(_.cuppingNotes).getOrElse(""),
      flavorNotes   = existing.map(_.flavorNotes).getOrElse("")
    )

    Database.upsertSample(sample)
    AppState.selectedBatchId = Some(id)
    AppState.reloadAll()
    AppState.loadBatchContext()      // batch baru mulai dari cacat/cupping kosong
    onNavigate(Page.Cacat)

