// Halaman identifikasi cacat — counter interaktif + panel ekuivalen live

import org.scalajs.dom
import org.scalajs.dom.{document, Element}
import Components.*

object PageCacat:

  private var panelEl: Option[Element] = None  // panel kanan, diganti saat counter berubah
  private var toastEl: Option[Element] = None  // toast aktif, dihapus sebelum toast baru
  private var pageEl:  Option[Element] = None  // kontainer halaman, tempat toast di-append

  def render(onNavigate: Page => Unit): Element =
    val page = div("page-content")
    pageEl = Some(page)

    val headerRight = el("button", "btn-outline")
    headerRight.innerHTML = "\u21ba Reset hitungan"
    headerRight.addEventListener("click", (_: dom.MouseEvent) =>
      AppState.updateAssessment(_.copy(defectCounts = Map.empty))
      onNavigate(Page.Cacat)                     // render ulang agar semua counter kembali 0
    )
    page.appendChild(pageHeader("Identifikasi cacat", "", Some(headerRight)))

    val layout = div("defect-layout")
    layout.appendChild(renderDefectMain())
    val panel = renderPanel()
    panelEl = Some(panel)
    layout.appendChild(panel)
    page.appendChild(layout); page

  private def renderDefectMain(): Element =
    val main = div()
    main.appendChild(renderDefectSection("Cacat penuh",    "Tiap temuan = 1,0 ekuivalen", AppState.fullDefects,    "DIHITUNG"))
    main.appendChild(renderDefectSection("Cacat sebagian", "",                             AppState.partialDefects, ""))
    val hint = div("keyboard-hint")
    hint.innerHTML =
      """<span class="kbd">&#x2328;</span>
        |<span><span class="kbd">TAB</span> pindah kelas</span>
        |<span><span class="kbd">1</span>&ndash;<span class="kbd">9</span> ubah jumlah</span>
        |<span><span class="kbd">&#x2318;Z</span> urungkan</span>""".stripMargin
    main.appendChild(hint); main

  private def renderDefectSection(title: String, metaPrefix: String,
      entries: List[DefectEntry], metaTag: String): Element =
    val sec = div("defect-section")
    val hdr = div("defect-section-header")
    hdr.appendChild(el("h2", "defect-section-title", title))
    if metaPrefix.nonEmpty || metaTag.nonEmpty then
      val meta = div("defect-section-meta"); meta.textContent = metaPrefix
      if metaTag.nonEmpty then meta.appendChild(span("counted", s" $metaTag"))
      hdr.appendChild(meta)
    sec.appendChild(hdr)

    val tbl   = document.createElement("table"); tbl.setAttribute("class", "defect-table")
    val thead = document.createElement("thead")
    val hrow  = document.createElement("tr")
    for (h, align) <- Seq("Kelas Cacat"->"left","Ciri"->"left","Jumlah / 100 g"->"right") do
      val th = document.createElement("th"); th.textContent = h
      th.setAttribute("style", s"text-align:$align"); hrow.appendChild(th)
    thead.appendChild(hrow); tbl.appendChild(thead)
    val tbody = document.createElement("tbody")
    for entry <- entries do tbody.appendChild(renderDefectRow(entry))
    tbl.appendChild(tbody); sec.appendChild(tbl); sec

  private def renderDefectRow(entry: DefectEntry): Element =
    val row    = document.createElement("tr")
    val tdName = document.createElement("td")
    tdName.appendChild(el("div", "defect-name", entry.name))
    tdName.appendChild(el("div", "defect-desc", entry.description))
    val tdCount = document.createElement("td"); tdCount.setAttribute("style", "text-align:right")
    tdCount.appendChild(renderCounter(entry))
    row.appendChild(tdName); row.appendChild(document.createElement("td"))
    row.appendChild(tdCount); row

  private def renderCounter(entry: DefectEntry): Element =
    def current: Int = AppState.currentAssessment.defectCounts.getOrElse(entry.name, 0)
    def change(delta: Int): Unit =               // perubahan lewat copy — data lama tidak dimutasi
      AppState.updateAssessment(a =>
        a.copy(defectCounts = GradingLogic.adjustCount(a.defectCounts, entry.name, delta)))

    val wrap    = div("defect-counter")
    val minus   = el("button", "counter-btn", "\u2212")
    val valueEl = el("span", if current > 0 then "counter-value nonzero" else "counter-value",
                     current.toString)
    val plus    = el("button", "counter-btn", "+")

    minus.addEventListener("click", (_: dom.MouseEvent) =>
      if current > 0 then
        change(-1)
        updateCounter(valueEl, current)
        showToast(s"${GradingLogic.shortName(entry.name)} \u22121 dicatat")
        refreshPanel()
    )
    plus.addEventListener("click", (_: dom.MouseEvent) =>
      change(1)
      updateCounter(valueEl, current)
      showToast(s"${GradingLogic.shortName(entry.name)} +1 dicatat")
      refreshPanel()
    )
    wrap.appendChild(minus); wrap.appendChild(valueEl); wrap.appendChild(plus); wrap

  private def updateCounter(el: Element, count: Int): Unit =
    el.textContent = count.toString
    el.setAttribute("class", if count > 0 then "counter-value nonzero" else "counter-value")

  private def renderPanel(): Element =
    val panel = div("defect-panel")
    panel.appendChild(el("div", "defect-panel-title", "Ekuivalen Cacat Penuh"))

    val scoreBig = div("defect-score-big")
    scoreBig.appendChild(el("span", "defect-score-number",
      f"${AppState.totalDefectEquiv}%.1f".replace('.', ',')))
    scoreBig.appendChild(span("defect-score-unit", " ek"))
    val lbl = div("defect-score-label"); lbl.textContent = "/ 100 g"
    scoreBig.appendChild(lbl); panel.appendChild(scoreBig)

    val bd = div("defect-breakdown")
    def bdRow(label: String, value: String): Unit =
      val r = div("defect-breakdown-row"); r.textContent = label
      r.appendChild(span("val", value)); bd.appendChild(r)
    bdRow("Kategori 1 \u00b7 Penuh",    f"${AppState.totalFullEquiv}%.1f")
    bdRow("Kategori 2 \u00b7 Sebagian", f"${AppState.totalPartialEquiv}%.1f")
    bdRow("Basis Sampel", "100 g")
    panel.appendChild(bd)

    val limit   = GradingLogic.SpecialtyDefectLimit  // batas specialty SCA
    val barWrap = div("defect-limit-bar-wrap")
    val lbl2    = div("defect-limit-label")
    lbl2.appendChild(span("", "Batas untuk Specialty"))
    lbl2.appendChild(span("", f"${AppState.totalDefectEquiv}%.1f / ${limit}%.1f"))
    barWrap.appendChild(lbl2)
    val bar  = div("defect-limit-bar")
    val pct  = GradingLogic.limitFillPercent(AppState.totalDefectEquiv)
    val fill = div(s"defect-limit-bar-fill${if AppState.totalDefectEquiv > limit then " over-limit" else ""}")
    fill.setAttribute("style", s"width:${pct}%")
    bar.appendChild(fill); barWrap.appendChild(bar); panel.appendChild(barWrap)

    val cutBlock = div("score-cut-estimate")
    cutBlock.appendChild(el("div", "score-cut-label", "Perkiraan Potongan Skor"))
    cutBlock.appendChild(el("div", "score-cut-value",
      s"\u2212${f"${AppState.scoreCutEstimate}%.2f".replace('.', ',')}"))
    panel.appendChild(cutBlock)

    val tags = AppState.activeDefectTags
    if tags.nonEmpty then
      val tp = div("defect-tags-panel")
      tp.appendChild(el("div", "defect-tags-title", "Kelas Cacat Ditemukan"))
      val tw = div("defect-tags")
      for (name, count) <- tags do
        val tag = div("defect-tag")
        tag.innerHTML = s"""$name <span class="tag-count">\u00d7$count</span>"""
        tw.appendChild(tag)
      tp.appendChild(tw); panel.appendChild(tp)
    panel

  private def refreshPanel(): Unit =             // ganti panel kanan tanpa rebuild halaman
    panelEl.foreach { old =>
      val layout = old.parentNode
      if layout != null then
        val np = renderPanel(); panelEl = Some(np)
        layout.replaceChild(np, old)
    }

  private def showToast(message: String): Unit = // hapus toast lama, tampilkan baru 3 detik
    toastEl.foreach { t => if t.parentNode != null then t.parentNode.removeChild(t) }
    pageEl.foreach { pg =>
      val t = Components.toast(message, "09:45", () => ())
      pg.appendChild(t); toastEl = Some(t)
      dom.window.setTimeout(
        () => { if t.parentNode != null then t.parentNode.removeChild(t) }, 3000)
    }
