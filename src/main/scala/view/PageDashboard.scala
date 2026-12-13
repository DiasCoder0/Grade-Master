// Halaman utama — statistik ringkas + tabel/list daftar batch sampel

package view

import model.*
import view.Components.*
import org.scalajs.dom
import org.scalajs.dom.{document, Element}

object PageDashboard:

  // State tampilan: "table" = tabel biasa, "list" = accordion/dropdown
  private var viewMode: String = "table"

  def render(onNavigate: Page => Unit, onSelectBatch: String => Unit): Element =
    val page = div("page-content")
    val hdrRight = searchBar("Cari sampel atau kebun",
      _ => refreshContent(page, onNavigate, onSelectBatch))
    page.appendChild(pageHeader("Dashboard", "", Some(hdrRight)))
    page.appendChild(renderStats())
    page.appendChild(renderFilterRow(onNavigate, page, onSelectBatch))
    page.appendChild(renderContent(onNavigate, onSelectBatch))
    page

  // Hapus konten lama dan render ulang dengan mode aktif
  private def refreshContent(page: Element, onNavigate: Page => Unit, onSelectBatch: String => Unit): Unit =
    val existing = page.querySelector(".data-table-wrap, .list-view-wrap")
    if existing != null then page.removeChild(existing)
    page.appendChild(renderContent(onNavigate, onSelectBatch))

  // Pilih renderer berdasarkan viewMode
  private def renderContent(onNavigate: Page => Unit, onSelectBatch: String => Unit): Element =
    if viewMode == "table" then renderTable(onNavigate, onSelectBatch)
    else renderListView(onNavigate, onSelectBatch)

  private def renderStats(): Element =
    val row = div("stats-row")
    def card(value: String, label: String): Element =
      val c = div("stat-card")
      c.appendChild(el("div", "stat-value", value))
      c.appendChild(el("div", "stat-label", label))
      c
    val avg = ScoreCalc.formatScore(AppState.avgScore, 1)
    row.appendChild(card(AppState.samples.length.toString, "Lot Tercatat"))
    row.appendChild(card(avg, "Rata-rata Skor"))
    row.appendChild(card(AppState.specialtyCount.toString, "Lot Specialty"))
    row.appendChild(card(AppState.flagCount.toString, "Flag Cacat"))
    row

  private def renderFilterRow(onNavigate: Page => Unit, page: Element, onSelectBatch: String => Unit): Element =
    val row  = div("filter-row")
    val tabs = div("filter-tabs")

    def tab(id: String, label: String, count: Int): Element =
      val t = el("button", s"filter-tab${if AppState.filterTab == id then " active" else ""}")
      t.innerHTML = s"""$label <span class="tab-count">$count</span>"""
      t.addEventListener("click", (_: dom.MouseEvent) =>
        AppState.filterTab = id
        onNavigate(Page.Dashboard)
      )
      t

    tabs.appendChild(tab("semua",     "Semua",         AppState.samples.length))
    tabs.appendChild(tab("perlu",     "Perlu dinilai", AppState.samples.count(_.status == SampleStatus.PerluDinilai)))
    tabs.appendChild(tab("ditandai",  "Ditandai",      AppState.samples.count(_.status == SampleStatus.Ditandai)))
    tabs.appendChild(tab("specialty", "Specialty",     AppState.specialtyCount))

    val actions    = div("filter-actions")
    val sortBtn    = el("button", "sort-btn", "\u2193 Skor tertinggi")

    // Tombol toggle view — ikon tabel dan ikon list
    val viewToggle = div("view-toggle")

    val btnTable = el("button",
      s"view-toggle-btn${if viewMode == "table" then " active" else ""}",
      "")
    btnTable.setAttribute("title", "Tampilan tabel")
    btnTable.innerHTML =
      """<svg width="15" height="15" viewBox="0 0 16 16" fill="none">
        |<rect x="1" y="1" width="14" height="3" rx="1" fill="currentColor" opacity=".85"/>
        |<rect x="1" y="6" width="14" height="3" rx="1" fill="currentColor" opacity=".85"/>
        |<rect x="1" y="11" width="14" height="3" rx="1" fill="currentColor" opacity=".85"/>
        |</svg>""".stripMargin

    val btnList = el("button",
      s"view-toggle-btn${if viewMode == "list" then " active" else ""}",
      "")
    btnList.setAttribute("title", "Tampilan list")
    btnList.innerHTML =
      """<svg width="15" height="15" viewBox="0 0 16 16" fill="none">
        |<rect x="1" y="1"  width="14" height="4" rx="1" stroke="currentColor" stroke-width="1.3" fill="none"/>
        |<rect x="1" y="7"  width="14" height="4" rx="1" stroke="currentColor" stroke-width="1.3" fill="none"/>
        |<rect x="1" y="13" width="6"  height="2" rx="1" fill="currentColor" opacity=".5"/>
        |</svg>""".stripMargin

    // Klik tombol tabel
    btnTable.addEventListener("click", (_: dom.MouseEvent) =>
      if viewMode != "table" then
        viewMode = "table"
        btnTable.classList.add("active")
        btnList.classList.remove("active")
        refreshContent(page, onNavigate, onSelectBatch)
    )

    // Klik tombol list/dropdown
    btnList.addEventListener("click", (_: dom.MouseEvent) =>
      if viewMode != "list" then
        viewMode = "list"
        btnList.classList.add("active")
        btnTable.classList.remove("active")
        refreshContent(page, onNavigate, onSelectBatch)
    )

    viewToggle.appendChild(btnTable)
    viewToggle.appendChild(btnList)
    actions.appendChild(sortBtn)
    actions.appendChild(viewToggle)
    row.appendChild(tabs); row.appendChild(actions)
    row

  // ── Mode 1: Tampilan Tabel ─────────────────────────────────────────────
  private def renderTable(onNavigate: Page => Unit, onSelectBatch: String => Unit): Element =
    val wrap  = div("data-table-wrap")
    val table = document.createElement("table")
    table.setAttribute("class", "data-table")

    val thead = document.createElement("thead")
    val hrow  = document.createElement("tr")
    for h <- Seq("Sampel","Asal","Proses","Cacat","Skor","Grade","Status","Dicatat","") do
      val th = document.createElement("th"); th.textContent = h; hrow.appendChild(th)
    thead.appendChild(hrow); table.appendChild(thead)

    val tbody = document.createElement("tbody")
    for s <- AppState.filteredSamples do
      val row = document.createElement("tr")

      val tdSampel = document.createElement("td")
      tdSampel.appendChild(el("div", "batch-code", s.batchCode))
      tdSampel.appendChild(el("div", "batch-name", s.lotName))

      val tdAsal   = document.createElement("td"); tdAsal.textContent   = s.origin
      val tdProses = document.createElement("td"); tdProses.textContent = s.process

      val tdCacat = document.createElement("td")
      tdCacat.appendChild(
        el("span", s"defect-count${if s.defectCount > 10 then " high" else ""}", s.defectCount.toString))

      val tdSkor = document.createElement("td")
      tdSkor.setAttribute("class", "score-cell")
      tdSkor.textContent = ScoreCalc.formatScore(s.score)

      val tdGrade  = document.createElement("td"); tdGrade.appendChild(gradeBadge(s.grade))
      val tdStatus = document.createElement("td"); tdStatus.appendChild(statusBadge(s.status))

      val tdDate = document.createElement("td")
      tdDate.setAttribute("class", "date-cell"); tdDate.textContent = s.date

      val tdChev = document.createElement("td")
      tdChev.setAttribute("class", "chevron-cell"); tdChev.textContent = "\u203a"

      for td <- Seq(tdSampel,tdAsal,tdProses,tdCacat,tdSkor,tdGrade,tdStatus,tdDate,tdChev) do
        row.appendChild(td)

      row.addEventListener("click", (_: dom.MouseEvent) =>
        AppState.selectedBatchId = Some(s.id)
        AppState.loadBatchContext()                 // muat konteks batch dari SQLite
        // Admin membuka laporan (read-only); Q-Grader melanjutkan ke form penilaian
        onNavigate(if AuthState.isAdmin then Page.Laporan else Page.SampelBaru)
      )
      tbody.appendChild(row)

    table.appendChild(tbody); wrap.appendChild(table)
    wrap

  // ── Mode 2: Tampilan List / Accordion ─────────────────────────────────
  // Setiap batch tampil sebagai card yang bisa diklik untuk expand detail
  private def renderListView(onNavigate: Page => Unit, onSelectBatch: String => Unit): Element =
    val wrap = div("list-view-wrap")

    for s <- AppState.filteredSamples do
      val card     = div("list-card")
      val header   = div("list-card-header")
      var expanded = false

      // Baris atas card: info ringkas + chevron
      val left = div("list-card-left")
      val indicator = el("span", "row-indicator")
      left.appendChild(indicator)
      val titleWrap = div()
      titleWrap.appendChild(el("div", "batch-code", s.batchCode))
      titleWrap.appendChild(el("div", "batch-name", s.lotName))
      left.appendChild(titleWrap)

      val mid = div("list-card-mid")
      mid.appendChild(el("span", "list-card-origin", s.origin))
      mid.appendChild(el("span", "list-card-process", s.process))

      val right = div("list-card-right")
      right.appendChild(el("span", "score-cell", ScoreCalc.formatScore(s.score)))
      right.appendChild(gradeBadge(s.grade))
      right.appendChild(statusBadge(s.status))

      val chevron = el("span", "list-chevron", "\u203a")  // rotasi saat expand

      header.appendChild(left)
      header.appendChild(mid)
      header.appendChild(right)
      header.appendChild(chevron)
      card.appendChild(header)

      // Panel detail yang muncul saat di-expand
      val detail = div("list-card-detail")
      detail.setAttribute("style", "display:none")

      def detailRow(label: String, value: String): Element =
        val r = div("list-detail-row")
        r.appendChild(el("span", "list-detail-label", label))
        r.appendChild(el("span", "list-detail-value", value))
        r

      detail.appendChild(detailRow("Asal Daerah",  s.origin))
      detail.appendChild(detailRow("Proses",        s.process))
      detail.appendChild(detailRow("Varietas",      s.variety))
      detail.appendChild(detailRow("Produsen",      s.producer))
      detail.appendChild(detailRow("Ketinggian",    s"${s.altitude} mdpl"))
      detail.appendChild(detailRow("Kadar Air",     f"${s.moisture}%.1f%%"))
      detail.appendChild(detailRow("Sangrai",       s.roastLevel))
      detail.appendChild(detailRow("Dicatat",       s.date))

      // Tombol buka form di dalam detail — admin diarahkan ke laporan read-only
      val openBtn = el("button", "list-open-btn")
      openBtn.innerHTML =
        if AuthState.isAdmin then "Lihat laporan &rarr;" else "Buka sampel &rarr;"
      openBtn.addEventListener("click", (_: dom.MouseEvent) =>
        AppState.selectedBatchId = Some(s.id)
        AppState.loadBatchContext()
        onNavigate(if AuthState.isAdmin then Page.Laporan else Page.SampelBaru)
      )
      detail.appendChild(openBtn)
      card.appendChild(detail)

      // Toggle expand/collapse saat header diklik
      header.addEventListener("click", (_: dom.MouseEvent) =>
        expanded = !expanded
        if expanded then
          detail.setAttribute("style", "display:block")
          card.classList.add("expanded")
          chevron.setAttribute("style", "transform:rotate(90deg)")
        else
          detail.setAttribute("style", "display:none")
          card.classList.remove("expanded")
          chevron.setAttribute("style", "transform:rotate(0deg)")
      )

      wrap.appendChild(card)

    wrap
