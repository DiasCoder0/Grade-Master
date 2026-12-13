package view

import model.*
import controller.App
import org.scalajs.dom
import org.scalajs.dom.{document, Element}

object Components:

  // ── Pembuat elemen DOM generik ──────────────────────────────────────────
  def el(tag: String, cls: String = "", text: String = ""): Element =
    val e = document.createElement(tag)
    if cls.nonEmpty  then e.setAttribute("class", cls)
    if text.nonEmpty then e.textContent = text
    e

  def div(cls: String = ""): Element                = el("div", cls)
  def span(cls: String, text: String = ""): Element = el("span", cls, text)
  def p(cls: String, text: String = ""): Element    = el("p", cls, text)

  // ── SVG ikon inline — warna mengikuti CSS `color` parent ───────────────
  val iconDashboard: String =
    """<svg width="14" height="14" viewBox="0 0 16 16" fill="none">
      |<rect x="1" y="1" width="6" height="6" rx="1" fill="currentColor" opacity=".8"/>
      |<rect x="9" y="1" width="6" height="6" rx="1" fill="currentColor" opacity=".8"/>
      |<rect x="1" y="9" width="6" height="6" rx="1" fill="currentColor" opacity=".8"/>
      |<rect x="9" y="9" width="6" height="6" rx="1" fill="currentColor" opacity=".8"/>
      |</svg>""".stripMargin

  val iconSample: String =
    """<svg width="14" height="14" viewBox="0 0 16 16" fill="none">
      |<circle cx="8" cy="8" r="6" stroke="currentColor" stroke-width="1.5"/>
      |<path d="M8 5v3l2 2" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
      |</svg>""".stripMargin

  val iconDefect: String =
    """<svg width="14" height="14" viewBox="0 0 16 16" fill="none">
      |<path d="M8 2L14 13H2L8 2Z" stroke="currentColor" stroke-width="1.5" stroke-linejoin="round"/>
      |<path d="M8 7v3" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
      |<circle cx="8" cy="11.5" r="0.75" fill="currentColor"/>
      |</svg>""".stripMargin

  val iconCupping: String =
    """<svg width="14" height="14" viewBox="0 0 16 16" fill="none">
      |<path d="M3 4h10v6a4 4 0 01-4 4H7a4 4 0 01-4-4V4z" stroke="currentColor" stroke-width="1.5"/>
      |<path d="M13 6h1a1 1 0 010 2h-1" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
      |</svg>""".stripMargin

  val iconReport: String =
    """<svg width="14" height="14" viewBox="0 0 16 16" fill="none">
      |<rect x="2" y="1" width="12" height="14" rx="1.5" stroke="currentColor" stroke-width="1.5"/>
      |<path d="M5 5h6M5 8h6M5 11h4" stroke="currentColor" stroke-width="1.2" stroke-linecap="round"/>
      |</svg>""".stripMargin

  val iconUsers: String =
    """<svg width="14" height="14" viewBox="0 0 16 16" fill="none">
      |<circle cx="6" cy="5.5" r="2.5" stroke="currentColor" stroke-width="1.5"/>
      |<path d="M2 13.5c0-2.2 1.8-3.5 4-3.5s4 1.3 4 3.5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
      |<circle cx="11.5" cy="6" r="2" stroke="currentColor" stroke-width="1.3"/>
      |<path d="M10.5 10.2c2 .1 3.5 1.2 3.5 3.1" stroke="currentColor" stroke-width="1.3" stroke-linecap="round"/>
      |</svg>""".stripMargin

  val iconSearch: String =
    """<svg width="14" height="14" viewBox="0 0 16 16" fill="none">
      |<circle cx="7" cy="7" r="4.5" stroke="currentColor" stroke-width="1.5"/>
      |<path d="M10.5 10.5L14 14" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
      |</svg>""".stripMargin

  // ── Sidebar kiri — navigasi utama aplikasi ─────────────────────────────
  def renderSidebar(onNavigate: Page => Unit): Element =
    val sidebar = div("sidebar")

    // Blok logo atas
    val logo    = div("sidebar-logo")
    val mark    = div("sidebar-logo-mark")
    val iconDiv = div("sidebar-logo-icon")
    val img     = document.createElement("img").asInstanceOf[dom.HTMLImageElement]
    img.src     = "./logo.png"
    img.setAttribute("style", "width:20px;height:20px;object-fit:contain;display:block;filter:brightness(0) invert(1)")
    iconDiv.appendChild(img)
    mark.appendChild(iconDiv)
    mark.appendChild(span("sidebar-logo-text", "GradeMaster"))
    logo.appendChild(mark)
    logo.appendChild(span("sidebar-logo-sub", "Penilaian Kopi Hijau"))
    sidebar.appendChild(logo)
    sidebar.appendChild(span("sidebar-section-label", "Ruang Kerja"))

    // Daftar menu navigasi — difilter sesuai role pengguna yang login.
    // Admin hanya melihat Dashboard (baca-saja), Laporan, dan Kelola Akun;
    // Q-Grader melihat seluruh alur penilaian tanpa halaman Kelola Akun.
    val nav = div("sidebar-nav")

    def navItem(icon: String, label: String, page: Page): Element =
      val item   = el("button", "sidebar-nav-item")
      if AppState.currentPage == page then item.classList.add("active") // tandai menu aktif
      val iconEl = div("sidebar-nav-icon")
      iconEl.innerHTML = icon
      item.appendChild(iconEl)
      item.appendChild(document.createTextNode(label))
      item.addEventListener("click", (_: dom.MouseEvent) => onNavigate(page))
      item

    val navItems: Seq[(String, String, Page)] = Seq(
      (iconDashboard, "Dashboard",    Page.Dashboard),
      (iconSample,    "Sampel baru",  Page.SampelBaru),
      (iconDefect,    "Cacat",        Page.Cacat),
      (iconCupping,   "Cupping",      Page.Cupping),
      (iconReport,    "Laporan",      Page.Laporan),
      (iconUsers,     "Kelola akun",  Page.KelolaAkun)
    )
    for (icon, label, page) <- navItems if AuthState.canAccess(page) do
      nav.appendChild(navItem(icon, label, page))
    sidebar.appendChild(nav)

    // Footer protokol & profil penilai
    val proto = div("sidebar-protocol")
    proto.innerHTML = "PROTOKOL<br>SCA 2004 &middot; sampel 100 g"
    sidebar.appendChild(proto)

    val profile = AuthState.currentUser.getOrElse(UserProfile("Guest", "", Role.QGrader, "-", "?"))
    val user    = div("sidebar-user")
    val avatar  = div("sidebar-user-avatar")
    avatar.textContent = profile.initials
    val info    = div("sidebar-user-info")
    val uname   = div("sidebar-user-name"); uname.textContent = profile.name
    val urole   = div("sidebar-user-role"); urole.textContent = s"${profile.role.label} \u00b7 ${profile.lab}"
    info.appendChild(uname); info.appendChild(urole)
    user.appendChild(avatar); user.appendChild(info)
    sidebar.appendChild(user)

    // Tombol logout
    val logoutBtn = el("button", "sidebar-logout")
    val logoutIcon = div("sidebar-nav-icon")
    logoutIcon.innerHTML =
      """<svg width="13" height="13" viewBox="0 0 16 16" fill="none">
        |<path d="M6 2H3a1 1 0 00-1 1v10a1 1 0 001 1h3" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
        |<path d="M11 11l3-3-3-3" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
        |<path d="M14 8H6" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
        |</svg>""".stripMargin
    logoutBtn.appendChild(logoutIcon)
    logoutBtn.appendChild(document.createTextNode("Keluar"))
    logoutBtn.addEventListener("click", (_: dom.MouseEvent) =>
      AuthState.logout()
      val appEl = document.getElementById("app")
      if appEl != null then App.mount(appEl)
    )
    sidebar.appendChild(logoutBtn)
    sidebar

  // ── Header halaman — judul + elemen opsional di kanan ──────────────────
  def pageHeader(title: String, subtitle: String = "", rightEl: Option[Element] = None): Element =
    val hdr  = div("page-header")
    val left = div()
    left.appendChild(el("h1", "page-title", title))
    if subtitle.nonEmpty then left.appendChild(p("page-subtitle", subtitle))
    hdr.appendChild(left)
    rightEl.foreach(hdr.appendChild)
    hdr

  // ── Search bar — menyimpan teks ke AppState lalu trigger callback ───────
  def searchBar(placeholder: String, onInput: String => Unit): Element =
    val wrap = div("search-bar")
    val ico  = span("search-icon"); ico.innerHTML = iconSearch
    val inp  = document.createElement("input").asInstanceOf[dom.HTMLInputElement]
    inp.setAttribute("type", "text")
    inp.setAttribute("placeholder", placeholder)
    inp.value = AppState.searchQuery
    inp.addEventListener("input", (_: dom.Event) =>
      AppState.searchQuery = inp.value
      onInput(inp.value)
    )
    wrap.appendChild(ico); wrap.appendChild(inp)
    wrap

  // ── Badge warna untuk Grade dan Status ─────────────────────────────────
  def gradeBadge(g: Grade): Element     = span(Grade.badgeClass(g), Grade.label(g))
  def statusBadge(s: SampleStatus): Element = span(SampleStatus.badgeClass(s), SampleStatus.label(s))

  // ── Toast notifikasi bawah layar — hilang otomatis setelah 3 detik ─────
  def toast(message: String, timeStr: String, onUndo: () => Unit): Element =
    val bar  = div("toast-bar")
    val t    = span("toast-time", timeStr)
    val msg  = document.createTextNode(s"\u00a0\u00a0$message\u00a0\u00a0")
    val undo = el("button", "toast-undo", "Urungkan")
    undo.addEventListener("click", (_: dom.MouseEvent) => onUndo())
    bar.appendChild(t); bar.appendChild(msg); bar.appendChild(undo)
    bar
