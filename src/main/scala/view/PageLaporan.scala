// Halaman laporan grade final — read-only, menampilkan semua hasil penilaian

package view

import model.*
import view.Components.*
import org.scalajs.dom
import org.scalajs.dom.{document, Element}
import Components.*

object PageLaporan:

  def render(onNavigate: Page => Unit): Element =
    val page       = div("page-content")
    val batch      = AppState.selectedBatch.getOrElse(AppState.samples.head)
    val finalScore = AppState.finalScore
    val grade      = Grade.fromScore(finalScore)

    val headerRight = div("flex-ac gap-8")
    val copyBtn = el("button","btn-outline"); copyBtn.innerHTML = "\u2398 Salin tautan"
    val dlBtn   = el("button","btn-outline"); dlBtn.innerHTML   = "\u2b07 Unduh PDF"
    headerRight.appendChild(copyBtn); headerRight.appendChild(dlBtn)
    page.appendChild(pageHeader("Laporan grade",
      s"${batch.batchCode} \u00b7 ${batch.lotName} \u00b7 terbit 18 Mar 2025",
      Some(headerRight)))

    val statusBar = div("laporan-status-bar")
    statusBar.innerHTML =
      """<span class="laporan-status-icon">&#x2713;</span>
        |<strong>FINAL</strong>
        |<span>Disetujui head cupper 18 Mar 2025 pukul 10:06</span>
        |<span style="margin-left:auto;font-family:monospace;font-size:10px;color:#999">
        |  VERIFIKASI: 4F7A-9C22-8031
        |</span>""".stripMargin
    page.appendChild(statusBar)

    val layout = div("laporan-layout")
    layout.appendChild(renderLaporanCard(batch, finalScore, grade))
    layout.appendChild(renderLaporanPanel())
    page.appendChild(layout); page

  private def renderLaporanCard(batch: BatchSample, finalScore: Double, grade: Grade): Element =
    val card = div("laporan-card")

    // Header kartu: logo kiri + ID laporan kanan
    val hdr     = div("laporan-card-header")
    val logoRow = div("laporan-logo-row")
    val logoIcon = div("laporan-logo-icon")
    val img = document.createElement("img").asInstanceOf[dom.HTMLImageElement]
    img.src = "./logo.png"
    img.setAttribute("style","width:18px;height:18px;object-fit:contain;display:block")
    logoIcon.appendChild(img)
    val logoText = div()
    logoText.appendChild(el("div","laporan-logo-name","GradeMaster"))
    logoText.appendChild(el("div","laporan-logo-sub","Penilaian kopi hijau \u00b7 Lab 02"))
    logoRow.appendChild(logoIcon); logoRow.appendChild(logoText)
    val reportId = div("laporan-report-id")
    reportId.innerHTML = s"""<div>Laporan <strong>CL-2410-01</strong></div><div>Terbit 18 Maret 2025</div>"""
    hdr.appendChild(logoRow); hdr.appendChild(reportId); card.appendChild(hdr)

    // Identitas sampel — grid 3 kolom
    val idSection = div("laporan-id-section")
    idSection.appendChild(el("div","laporan-id-section-title","Identitas Sampel"))
    val grid = div("laporan-id-grid")
    def idRow(key: String, value: String): Element =
      val r = div("laporan-id-row")
      r.appendChild(el("div","laporan-id-key",key)); r.appendChild(el("div","laporan-id-val",value)); r
    grid.appendChild(idRow("Kode Sampel",   batch.batchCode))
    grid.appendChild(idRow("Varietas",      batch.variety))
    grid.appendChild(idRow("Produsen",      batch.producer))
    grid.appendChild(idRow("Proses",        batch.process))
    grid.appendChild(idRow("Daerah",        batch.origin))
    grid.appendChild(idRow("Panen",         batch.harvestSeason))
    grid.appendChild(idRow("Ketinggian",    s"${batch.altitude} mdpl"))
    grid.appendChild(idRow("Ukuran Sampel", "100 g kopi hijau"))
    idSection.appendChild(grid); card.appendChild(idSection)

    // Blok skor gelap — angka besar + grade + kalkulasi ringkas
    val scoreBlock = div("laporan-score-block")
    val scoreLeft  = div("laporan-score-left")
    val scoreNum   = el("span","laporan-score-number", f"$finalScore%.2f".replace('.',','))
    scoreNum.appendChild(el("span","laporan-score-max"," / 100"))
    scoreLeft.appendChild(scoreNum)
    val scoreGrade = div("laporan-score-grade"); scoreGrade.appendChild(Components.gradeBadge(grade))
    scoreLeft.appendChild(scoreGrade)
    val gradeLabel = el("div","")
    gradeLabel.textContent = "Grade Specialty \u00b7 Band 85\u201389,99"
    gradeLabel.setAttribute("style","font-size:11px;color:rgba(255,255,255,0.4);margin-top:4px")
    scoreLeft.appendChild(gradeLabel)

    val scoreRight = div("laporan-score-right")
    // ScoreCalc.formatScore (pure function) untuk format angka
    // Grade.gradeLabel (function composition andThen) untuk teks grade
    scoreRight.innerHTML =
      s"""<div>Cupping</div><div><strong>${ScoreCalc.formatScore(AppState.cuppingSubtotal)}</strong></div>
         |<div>Cacat</div><div><strong>${ScoreCalc.formatScore(AppState.totalDefectEquiv, 1)} EK</strong></div>
         |<div>Potongan</div><div><strong>\u2212${ScoreCalc.formatScore(AppState.scoreCutEstimate)}</strong></div>""".stripMargin
    scoreBlock.appendChild(scoreLeft); scoreBlock.appendChild(scoreRight); card.appendChild(scoreBlock)

    // Grid skor atribut — nama + mini bar + nilai
    val attrsGrid = div("laporan-attrs-grid")
    for attr <- AppState.cuppingAttrs do
      val r = div("laporan-attr-row")
      r.appendChild(el("span","laporan-attr-name",attr.name))
      val barWrap = div("laporan-attr-bar")
      val fill    = div("laporan-attr-bar-fill")
      fill.setAttribute("style", f"width:${attr.score * 10}%.0f%%")
      barWrap.appendChild(fill); r.appendChild(barWrap)
      r.appendChild(el("span","laporan-attr-score", f"${attr.score}%.2f".replace('.',',')))
      attrsGrid.appendChild(r)
    card.appendChild(attrsGrid)

    // Ringkasan cacat + verdict
    val defectSummary = div("laporan-defect-summary")
    defectSummary.appendChild(el("div","laporan-defect-title",
      s"Ringkasan Cacat \u00b7 ${f"${AppState.totalDefectEquiv}%.1f".replace('.',',')} EK / 100 g"))
    val defTags    = div("laporan-defect-tags")
    val activeDefs = (AppState.fullDefects ++ AppState.partialDefects).filter(_.count > 0)
    for d <- activeDefs do
      val tag = el("span","badge badge-sangatbaik",
        s"${d.name.split(" ").take(2).mkString(" ")} \u00d7${d.count}")
      tag.setAttribute("style","margin-right:4px;margin-bottom:4px")
      defTags.appendChild(tag)
    if activeDefs.isEmpty then defTags.textContent = "Tidak ada cacat ditemukan"
    defectSummary.appendChild(defTags)
    val verdict = div("laporan-verdict")
    verdict.textContent =
      "Masih di bawah batas 5,0 ekuivalen untuk specialty. " +
      "Tidak ada cacat primer (kategori 1) di atas toleransi; tidak ada catatan taint atau karantina."
    defectSummary.appendChild(verdict); card.appendChild(defectSummary)
    card

  private def renderLaporanPanel(): Element =
    val panel = div("laporan-panel")

    val dlSection = div("laporan-panel-section")
    val dlBtn     = el("button","btn-primary"); dlBtn.setAttribute("style","border-radius:6px")
    dlBtn.innerHTML = "\u2b07 Unduh PDF"; dlSection.appendChild(dlBtn); panel.appendChild(dlSection)

    // Jejak audit
    val auditSection = div("laporan-panel-section")
    auditSection.appendChild(el("div","laporan-panel-label","Jejak Audit"))
    def auditRow(key: String, value: String): Element =
      val r = div("laporan-audit-row"); r.textContent = key; r.appendChild(span("val",value)); r
    auditSection.appendChild(auditRow("ID Laporan",   "CL-2410-01"))
    auditSection.appendChild(auditRow("Checksum",     "4F7A-9C22-8031"))
    auditSection.appendChild(auditRow("Diterima pada","18 Mar 2025, 10:06"))
    panel.appendChild(auditSection)

    // Lot terakhir dari kebun yang sama
    val lotSection = div("laporan-panel-section")
    lotSection.appendChild(el("div","laporan-panel-label","Kebun Sama \u00b7 Lot Terakhir"))
    def lotRow(code: String, score: String, gradeLabel: String): Element =
      val r     = div("laporan-lot-row")
      val right = div(); right.setAttribute("style","text-align:right")
      right.appendChild(el("div","fw-600",score))
      right.appendChild(el("div","text-muted text-sm",gradeLabel))
      r.appendChild(el("span","laporan-lot-id",code)); r.appendChild(right); r
    lotSection.appendChild(lotRow("BATCH-2384","86,75","Istimewa"))
    lotSection.appendChild(lotRow("BATCH-2311","84,25","Sangat baik"))
    lotSection.appendChild(lotRow("BATCH-2276","82,00","Sangat baik"))
    panel.appendChild(lotSection)
    panel
