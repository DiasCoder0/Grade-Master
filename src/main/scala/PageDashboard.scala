// Halaman utama — statistik ringkas + tabel daftar batch sampel

import org.scalajs.dom
import org.scalajs.dom.{document, Element}
import Components.*

object PageDashboard:

  def render(onNavigate: Page => Unit, onSelectBatch: String => Unit): Element =
    val page = div("page-content")
    val hdrRight = searchBar("Cari sampel atau kebun",
      _ => refreshTable(page, onNavigate, onSelectBatch))
    page.appendChild(pageHeader("Dashboard", "", Some(hdrRight)))
    page.appendChild(renderStats())
    page.appendChild(renderFilterRow(onNavigate))
    page.appendChild(renderTable(onNavigate, onSelectBatch))
    page

  private def refreshTable(page: Element, onNavigate: Page => Unit, onSelectBatch: String => Unit): Unit =
    val existing = page.querySelector(".data-table-wrap")  // hapus tabel lama
    if existing != null then page.removeChild(existing)
    page.appendChild(renderTable(onNavigate, onSelectBatch))

  private def renderStats(): Element =
    val row = div("stats-row")
    def card(value: String, label: String): Element =
      val c = div("stat-card")
      c.appendChild(el("div", "stat-value", value))
      c.appendChild(el("div", "stat-label", label))
      c
    val avg = ScoreCalc.formatScore(AppState.avgScore, 1)  // pure function formatScore
    row.appendChild(card(AppState.samples.length.toString, "Lot Tercatat"))
    row.appendChild(card(avg, "Rata-rata Skor"))
    row.appendChild(card(AppState.specialtyCount.toString, "Lot Specialty"))
    row.appendChild(card(AppState.flagCount.toString, "Flag Cacat"))
    row

  private def renderFilterRow(onNavigate: Page => Unit): Element =
    val row  = div("filter-row")
    val tabs = div("filter-tabs")

    def tab(id: String, label: String, count: Int): Element =
      val t = el("button", s"filter-tab${if AppState.filterTab == id then " active" else ""}")
      t.innerHTML = s"""$label <span class="tab-count">$count</span>"""
      t.addEventListener("click", (_: dom.MouseEvent) =>
        AppState.filterTab = id
        onNavigate(Page.Dashboard)             // re-render dengan filter baru
      )
      t

    tabs.appendChild(tab("semua",     "Semua",         AppState.samples.length))
    tabs.appendChild(tab("perlu",     "Perlu dinilai", AppState.samples.count(_.status == SampleStatus.PerluDinilai)))
    tabs.appendChild(tab("ditandai",  "Ditandai",      AppState.samples.count(_.status == SampleStatus.Ditandai)))
    tabs.appendChild(tab("specialty", "Specialty",     AppState.specialtyCount))

    val actions = div("filter-actions")
    val viewToggle = div("view-toggle")
    viewToggle.appendChild(el("button", "view-toggle-btn active", "\u25a6"))
    viewToggle.appendChild(el("button", "view-toggle-btn", "\u25a4"))
    actions.appendChild(el("button", "sort-btn", "\u2193 Skor tertinggi"))
    actions.appendChild(viewToggle)
    row.appendChild(tabs); row.appendChild(actions)
    row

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
      tdSampel.appendChild(el("span", "row-indicator"))   // garis hijau dekoratif
      tdSampel.appendChild(el("div", "batch-code", s.batchCode))
      tdSampel.appendChild(el("div", "batch-name", s.lotName))

      val tdAsal   = document.createElement("td"); tdAsal.textContent   = s.origin
      val tdProses = document.createElement("td"); tdProses.textContent = s.process

      val tdCacat = document.createElement("td")
      tdCacat.appendChild(                               // merah jika > 10 temuan
        el("span", s"defect-count${if s.defectCount > 10 then " high" else ""}", s.defectCount.toString))

      val tdSkor = document.createElement("td")
      tdSkor.setAttribute("class", "score-cell")
      // Grade.gradeLabelAndClass: function composition — skor → (label, cssClass) sekaligus
      val (glabel, gcls) = Grade.gradeLabelAndClass(s.score)
      tdSkor.textContent = ScoreCalc.formatScore(s.score)   // pure function formatScore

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
        onNavigate(Page.SampelBaru)
      )
      tbody.appendChild(row)

    table.appendChild(tbody); wrap.appendChild(table)
    wrap
