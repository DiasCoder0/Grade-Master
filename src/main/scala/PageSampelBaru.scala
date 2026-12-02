// Form pencatatan identitas & persiapan sampel baru

import org.scalajs.dom
import org.scalajs.dom.{document, Element, HTMLInputElement, HTMLSelectElement}
import Components.*

object PageSampelBaru:

  def render(onNavigate: Page => Unit): Element =
    val page = div("page-content")
    page.appendChild(pageHeader("Pencatatan sample"))
    val layout = div("form-layout")
    layout.appendChild(renderFormMain(onNavigate))
    layout.appendChild(renderSidePanel(onNavigate))
    page.appendChild(layout)
    page.appendChild(Components.toast("Draf tersimpan otomatis", "12:04", () => ()))
    page

  private def renderFormMain(onNavigate: Page => Unit): Element =
    val main = div("form-main")
    main.appendChild(renderIdentitas())
    main.appendChild(renderPersiapan())
    main

  private def renderIdentitas(): Element =
    val sec   = div("form-section")
    val hdr   = div("form-section-header")
    hdr.appendChild(el("h2", "form-section-title", "Identitas sampel"))
    hdr.appendChild(span("form-section-hint", "Sesuai tiket lot"))
    sec.appendChild(hdr)

    val batch = AppState.selectedBatch.getOrElse(AppState.samples.head)
    val grid  = div("form-grid")

    def field(label: String, value: String, highlighted: Boolean = false): Element =
      val f   = div("form-field")
      val inp = document.createElement("input").asInstanceOf[HTMLInputElement]
      inp.setAttribute("class", s"form-input${if highlighted then " highlighted" else ""}")
      inp.value = value
      f.appendChild(el("label", "form-label", label))
      f.appendChild(inp); f

    def selectField(label: String, options: Seq[String], selected: String): Element =
      val f    = div("form-field")
      val wrap = div("form-select-wrap")
      val sel  = document.createElement("select").asInstanceOf[HTMLSelectElement]
      sel.setAttribute("class", "form-select")
      for opt <- options do
        val o = document.createElement("option"); o.textContent = opt
        if opt == selected then o.setAttribute("selected", "true")
        sel.appendChild(o)
      wrap.appendChild(sel)
      f.appendChild(el("label", "form-label", label))
      f.appendChild(wrap); f

    grid.appendChild(field("Kode Sampel",      "BATCH-2410", highlighted = true))
    grid.appendChild(field("Produsen / Kebun",  batch.producer))
    grid.appendChild(field("Asal Daerah",       batch.origin))
    grid.appendChild(field("Ketinggian (MDPL)", batch.altitude))
    grid.appendChild(selectField("Varietas",
      Seq("Sigarar Utang","Typica","Bourbon","Lainnya"), batch.variety))
    grid.appendChild(selectField("Proses",
      Seq("Basah","Natural","Madu","Giling basah","Semi basah"), batch.process))
    grid.appendChild(field("Musim Panen",    batch.harvestSeason))
    grid.appendChild(field("Tanggal Datang", batch.arrivalDate))
    sec.appendChild(grid); sec

  private def renderPersiapan(): Element =
    val sec  = div("form-section")
    val hdr  = div("form-section-header")
    hdr.appendChild(el("h2", "form-section-title", "Persiapan & kadar air"))
    hdr.appendChild(span("form-section-hint", "Sampel dinilai per 100 g"))
    sec.appendChild(hdr)

    val batch = AppState.selectedBatch.getOrElse(AppState.samples.head)
    val grid  = div("form-grid")

    def field(label: String, value: String): Element =
      val f   = div("form-field")
      val inp = document.createElement("input").asInstanceOf[HTMLInputElement]
      inp.setAttribute("class", "form-input"); inp.value = value
      f.appendChild(el("label", "form-label", label)); f.appendChild(inp); f

    def selectField(label: String, options: Seq[String], selected: String): Element =
      val f    = div("form-field")
      val wrap = div("form-select-wrap")
      val sel  = document.createElement("select").asInstanceOf[HTMLSelectElement]
      sel.setAttribute("class", "form-select")
      for opt <- options do
        val o = document.createElement("option"); o.textContent = opt
        if opt == selected then o.setAttribute("selected", "true")
        sel.appendChild(o)
      wrap.appendChild(sel)
      f.appendChild(el("label", "form-label", label)); f.appendChild(wrap); f

    grid.appendChild(field("Berat (g)",               batch.weight.toInt.toString))
    grid.appendChild(field("Ukuran Sampel (gram)",     batch.sampleSize.toString))
    grid.appendChild(field("Kadar Air (%)",             f"${batch.moisture}%.1f"))
    grid.appendChild(field("Aktivitas Air",             f"${batch.waterActivity}%.2f"))
    grid.appendChild(selectField("Tingkat Sangrai",
      Seq("Light - Agtron 65","Light - Agtron 68","Medium - Agtron 58",
          "Medium - Agtron 55","Medium - Agtron 60"), batch.roastLevel))
    grid.appendChild(field("Istirahat Sebelum Cicip (Hari)", batch.restDays.toString))

    val info = div("form-info-box")                     // kotak info melebar 2 kolom
    info.setAttribute("style", "grid-column: 1 / -1")
    info.appendChild(span("form-info-icon", "\u24d8"))
    info.appendChild(document.createTextNode(
      " Penghitungan cacat memakai subsampel hijau 100 g. " +
      "Berat temuan diskalakan kembali ke 100 g saat sistem menghitung ekuivalensi cacat penuh."))
    grid.appendChild(info)
    sec.appendChild(grid); sec

  private def renderSidePanel(onNavigate: Page => Unit): Element =
    val panel = div("form-sidebar-panel")
    val block = div("session-info-block")

    def infoRow(key: String, value: String): Element =
      val row = div("session-info-row")
      row.appendChild(span("session-info-key", key))
      row.appendChild(span("session-info-val", value))
      row

    block.appendChild(infoRow("Sesi",        ""))
    block.appendChild(infoRow("Cupper",       "Aulia Rahman"))
    block.appendChild(infoRow("Protokol",     "SCA 2004"))
    block.appendChild(infoRow("Cangkir",      "5 cangkir per sampel"))
    block.appendChild(infoRow("Tanggal Sesi", "18 Mar 2025"))
    panel.appendChild(block)

    val btn = el("button", "btn-primary")
    btn.innerHTML = "Identifikasi cacat &rarr;"
    btn.addEventListener("click", (_: dom.MouseEvent) => onNavigate(Page.Cacat))
    panel.appendChild(btn)

    val hint = div("autosave-hint")
    hint.textContent = "Tersimpan otomatis \u00b7 3 menit lalu"
    panel.appendChild(hint)
    panel
