// Halaman penilaian atribut cupping SCA 2004 — dot-bar + input skor + panel grade live

package view

import model.*
import view.Components.*
import org.scalajs.dom
import org.scalajs.dom.{document, Element, HTMLInputElement}

object PageCupping:

  private var onNavigateFn: Option[Page => Unit] = None  // disimpan agar refreshPanel bisa pakai
  private var panelEl: Option[Element]           = None  // panel kanan, diganti saat skor berubah

  val allFlavorNotes: Seq[String] = Seq(
    "melati","jeruk siam","gula aren","nib kakao","body lembut",
    "apel hijau","karamel","kacang","berry","teh hitam","cokelat"
  )

  def render(onNavigate: Page => Unit): Element =
    onNavigateFn = Some(onNavigate)
    val page        = div("page-content")
    val headerRight = div()
    headerRight.setAttribute("style", "display:flex;align-items:center;gap:8px")
    val tabSCA = el("button", "cupping-panel-tab active"); tabSCA.textContent = "SCA 2004"
    tabSCA.setAttribute("style","padding:6px 12px;border-radius:4px;font-size:11px;border:1px solid #ddd;background:#1a2318;color:#fff")
    headerRight.appendChild(tabSCA)
    
    page.appendChild(pageHeader("Skor cupping & grade", "protokol SCA 2004", Some(headerRight)))

    val layout = div("cupping-layout")
    layout.appendChild(renderCuppingMain())
    val panel = renderPanel(onNavigate); panelEl = Some(panel)
    layout.appendChild(panel)
    page.appendChild(layout); page

  private def renderCuppingMain(): Element =
    val main = div()

    val sec1 = div("cupping-section")                // section atribut rasa
    val grp1 = div("cupping-attr-group-label")
    grp1.innerHTML = """Atribut Cangkir <span class="cupping-attr-group-meta">Dinilai pada skala referensi 6 poin, 0&ndash;10</span>"""
    sec1.appendChild(grp1)
    for attr <- AppState.cuppingAttrs.filterNot(_.isConsistency) do sec1.appendChild(renderAttrRow(attr))
    main.appendChild(sec1)

    val sec2 = div("cupping-section")                // section konsistensi cangkir
    val grp2 = div("cupping-attr-group-label")
    grp2.innerHTML = """Konsistensi Cangkir <span class="cupping-attr-group-meta">5 dari 5 cangkir identik &middot; Tanpa taint</span>"""
    sec2.appendChild(grp2)
    for attr <- AppState.cuppingAttrs.filter(_.isConsistency) do sec2.appendChild(renderAttrRow(attr))
    main.appendChild(sec2)

    main.appendChild(renderNotesSection()); main

  private def renderAttrRow(attr: CuppingAttribute): Element =
    val row      = div("cupping-attr-row")
    val nameDiv  = div()
    nameDiv.appendChild(el("div", "cupping-attr-name", attr.name))
    nameDiv.appendChild(el("div", "cupping-attr-desc", attr.description))
    val dotsWrap = div("score-dots"); buildDots(dotsWrap, attr)

    val scoreInp = document.createElement("input").asInstanceOf[HTMLInputElement]
    scoreInp.setAttribute("class","cupping-score-input"); scoreInp.setAttribute("type","number")
    scoreInp.setAttribute("min","0"); scoreInp.setAttribute("max","10"); scoreInp.setAttribute("step","0.25")
    scoreInp.value = f"${attr.score}%.2f"
    scoreInp.addEventListener("change", (_: dom.Event) =>
      val v = scoreInp.value.toDoubleOption.getOrElse(attr.score)
      attr.score = math.max(0.0, math.min(10.0, v))  // clamp 0–10
      AppState.saveCuppingScore(attr)                // write-through ke SQLite
      scoreInp.value = f"${attr.score}%.2f"
      refreshDots(dotsWrap, attr.score); refreshPanel()
    )
    row.appendChild(nameDiv); row.appendChild(dotsWrap); row.appendChild(scoreInp); row

  private def buildDots(dotsWrap: Element, attr: CuppingAttribute): Unit =
    dotsWrap.innerHTML = ""
    val filled = math.round(attr.score).toInt
    for i <- 1 to 10 do
      val dot = div(s"score-dot${if i <= filled then " filled" else ""}")
      val idx = i                                    // tangkap nilai loop untuk closure
      dot.addEventListener("click", (_: dom.MouseEvent) =>
        attr.score = idx.toDouble
        AppState.saveCuppingScore(attr)             // write-through ke SQLite
        refreshDots(dotsWrap, attr.score); refreshPanel())
      dotsWrap.appendChild(dot)

  private def refreshDots(dotsWrap: Element, score: Double): Unit =
    val filled = math.round(score).toInt             // update class tanpa rebuild elemen
    val dots   = dotsWrap.querySelectorAll(".score-dot")
    for i <- 0 until dots.length do
      if i < filled then dots(i).classList.add("filled") else dots(i).classList.remove("filled")

  private def renderNotesSection(): Element =
    val sec = div("cupping-notes-section")
    val hdr = div("form-section-header")
    hdr.appendChild(el("h2","form-section-title","Catatan Cita Rasa"))
    hdr.appendChild(span("text-muted text-sm",
      s"${AuthState.currentUser.map(_.name).getOrElse("—")} \u00b7 sesi aktif"))
    sec.appendChild(hdr)

    val tagsWrap = div("flavor-tags")
    for note <- allFlavorNotes do
      val tag = el("span", s"flavor-tag${if AppState.flavorNotesActive.contains(note) then " active" else ""}", note)
      tag.addEventListener("click", (_: dom.MouseEvent) =>
        if AppState.flavorNotesActive.contains(note) then
          AppState.flavorNotesActive -= note; tag.classList.remove("active")
        else
          AppState.flavorNotesActive += note; tag.classList.add("active")
        AppState.saveCuppingNotes()                // simpan tag rasa ke SQLite
      )
      tagsWrap.appendChild(tag)
    sec.appendChild(tagsWrap)

    val ta = document.createElement("textarea").asInstanceOf[dom.HTMLTextAreaElement]
    ta.setAttribute("class","notes-textarea"); ta.setAttribute("placeholder","Catatan cita rasa dan observasi...")
    ta.value = AppState.cuppingNotes
    // simpan catatan saat nilai berubah (event change = setelah blur/commit)
    ta.addEventListener("change", (_: dom.Event) =>
      AppState.cuppingNotes = ta.value
      AppState.saveCuppingNotes())                 // write-through ke SQLite
    sec.appendChild(ta); sec

  private def renderPanel(onNavigate: Page => Unit): Element =
    val panel    = div("cupping-panel")
    val tabs     = div("cupping-panel-tabs")
    val tabSCA   = el("button","cupping-panel-tab active","SCA 2004")
    tabs.appendChild(tabSCA)
    panel.appendChild(tabs)

    val calc     = div("grade-calc-block")
    val subtotal = AppState.cuppingSubtotal
    val cut      = AppState.scoreCutEstimate
    val total    = AppState.finalScore
    val defEq    = AppState.totalDefectEquiv

    def calcRow(label: String, value: String, deduct: Boolean = false): Element =
      val r = div(s"grade-calc-row${if deduct then " deduction" else ""}")
      r.textContent = label; r.appendChild(span("val", value)); r

    // Gunakan ScoreCalc (pure function) dan Grade.gradeLabel (function composition)
    calc.appendChild(calcRow("Subtotal cupping",
      ScoreCalc.formatScore(subtotal)))
    calc.appendChild(calcRow(
      s"Potongan cacat \u00b7 ${ScoreCalc.formatScore(defEq, 1)} ek",
      s"\u2212${ScoreCalc.formatScore(cut)}", deduct = true))
    calc.appendChild(calcRow(
      s"${ScoreCalc.formatScore(defEq,1)} ek \u00d7 0,5 = ${ScoreCalc.formatScore(cut)} poin",""))
    panel.appendChild(calc)

    val finalBlock = div("grade-final-block")
    val scoreRow   = div(); scoreRow.setAttribute("style","display:flex;align-items:baseline;gap:8px")
    scoreRow.appendChild(el("span","grade-final-score", f"$total%.2f".replace('.',',')))
    val gb = gradeBadge(Grade.fromScore(total))
    gb.setAttribute("class", s"${Grade.badgeClass(Grade.fromScore(total))} grade-final-badge")
    scoreRow.appendChild(gb); finalBlock.appendChild(scoreRow)
    // Gunakan Grade.gradeLabel (function composition andThen) untuk teks grade
    val gradeRange = div("text-muted text-sm mt-4")
    gradeRange.textContent = s"${Grade.gradeLabel(total)} \u00b7 85\u201389,99"
    finalBlock.appendChild(gradeRange)

    val scaleBar = div("grade-scale-bar")
    val pct      = ((total - 70.0) / 30.0) * 100.0  // posisi marker 70–100
    val marker   = div("grade-scale-marker"); marker.setAttribute("style", f"left:${pct.toInt}%%")
    scaleBar.appendChild(marker); finalBlock.appendChild(scaleBar)
    val sl = div("grade-scale-labels")
    sl.innerHTML = "<span>70</span><span>75</span><span>80</span><span>85</span><span>90</span><span>95</span><span>100</span>"
    finalBlock.appendChild(sl); panel.appendChild(finalBlock)

    val actBlock = div("grade-action-block")
    val lockBtn  = el("button","btn-primary")
    lockBtn.setAttribute("style","border-radius:6px;margin-bottom:8px")
    lockBtn.innerHTML = "Kunci grade &amp; buat laporan &rarr;"
    lockBtn.addEventListener("click", (_: dom.MouseEvent) =>
      AppState.saveGrade()                          // simpan skor final & status ke SQLite
      onNavigate(Page.Laporan))

    val recupBtn = el("button","btn-secondary"); recupBtn.setAttribute("style","border-radius:6px;cursor:pointer")
    recupBtn.textContent = "Cicip ulang sampel"
    recupBtn.addEventListener("click", (_: dom.MouseEvent) =>
      // Reset semua skor ke default, hapus skor tersimpan di SQLite,
      // lalu kembali ke halaman cacat untuk input ulang dari awal
      AppState.resetCupping()
      onNavigate(Page.Cacat)
    )
    
    actBlock.appendChild(lockBtn); actBlock.appendChild(recupBtn); panel.appendChild(actBlock)
    panel

  private def refreshPanel(): Unit =             // ganti panel kanan tanpa reload halaman
    for old <- panelEl; nav <- onNavigateFn do
      val layout = old.parentNode
      if layout != null then
        val np = renderPanel(nav); panelEl = Some(np)
        layout.replaceChild(np, old)
