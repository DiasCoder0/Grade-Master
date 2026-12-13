// Root renderer & router — membangun shell UI dan menentukan halaman aktif

package controller

import model.*
import view.*
import view.Components.*
import org.scalajs.dom
import org.scalajs.dom.{document, Element}

object App:

  def mount(root: Element): Unit =
    root.innerHTML = ""
    if !AuthState.isLoggedIn then
      root.appendChild(PageLogin.render(() => { root.innerHTML = ""; mountApp(root) }))
    else
      mountApp(root)

  private def mountApp(root: Element): Unit =
    root.appendChild(renderSidebar(navigateTo))
    val mainArea = div("main-area")
    mainArea.appendChild(renderPage())
    root.appendChild(mainArea)

  private def navigateTo(page: Page): Unit =  // ganti halaman: update state → render ulang
    // Guard role: halaman di luar hak akses role diarahkan ke Dashboard
    AppState.currentPage = if AuthState.canAccess(page) then page else Page.Dashboard
    val appEl = document.getElementById("app")
    if appEl != null then { appEl.innerHTML = ""; mount(appEl) }

  private def renderPage(): Element =         // pilih komponen berdasarkan halaman aktif
    AppState.currentPage match
      case Page.Dashboard  => PageDashboard.render(navigateTo, selectBatch)
      case Page.SampelBaru => PageSampelBaru.render(navigateTo)
      case Page.Cacat      => PageCacat.render(navigateTo)
      case Page.Cupping    => PageCupping.render(navigateTo)
      case Page.Laporan    => PageLaporan.render(navigateTo)
      case Page.KelolaAkun => PageKelolaAkun.render(navigateTo)

  private def selectBatch(batchId: String): Unit = // klik baris tabel → buka form batch
    AppState.selectedBatchId = Some(batchId)
    AppState.loadBatchContext()              // muat cacat/cupping batch ini dari SQLite
    navigateTo(Page.SampelBaru)

