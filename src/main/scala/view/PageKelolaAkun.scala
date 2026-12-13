// Halaman manajemen akun (khusus Admin) — daftar pengguna + tambah/hapus akun.
// Semua perubahan langsung ditulis ke tabel users di SQLite.

package view

import model.*
import view.Components.*
import org.scalajs.dom
import org.scalajs.dom.{document, Element, HTMLInputElement, HTMLSelectElement}

object PageKelolaAkun:

  def render(onNavigate: Page => Unit): Element =
    val page = div("page-content")

    val users = Database.listUsers()
    page.appendChild(pageHeader("Manajemen akun",
      s"${users.size} akun terdaftar \u00b7 peran: Q-Grader & Admin"))

    val layout = div("form-layout")
    layout.appendChild(renderUserTable(users, onNavigate))
    layout.appendChild(renderAddForm(onNavigate))
    page.appendChild(layout)
    page

  // ── Tabel daftar pengguna ────────────────────────────────────────────────
  private def renderUserTable(users: List[Map[String, String]],
      onNavigate: Page => Unit): Element =
    val main = div("form-main")
    val sec  = div("form-section")

    val hdr = div("form-section-header")
    hdr.appendChild(el("h2", "form-section-title", "Daftar pengguna"))
    hdr.appendChild(span("form-section-hint", "Tersimpan di SQLite \u00b7 tabel users"))
    sec.appendChild(hdr)

    val wrap  = div("data-table-wrap")
    val table = document.createElement("table")
    table.setAttribute("class", "data-table")

    val thead = document.createElement("thead")
    val hrow  = document.createElement("tr")
    for h <- Seq("Nama", "Email", "Peran", "Lab", "") do
      val th = document.createElement("th"); th.textContent = h; hrow.appendChild(th)
    thead.appendChild(hrow); table.appendChild(thead)

    val tbody = document.createElement("tbody")
    for u <- users do
      val row  = document.createElement("tr")
      val role = Role.fromName(u.getOrElse("role", "qgrader"))
      val self = AuthState.currentUser.exists(_.email == u.getOrElse("email", ""))

      def cell(text: String): org.scalajs.dom.Element =
        val td = document.createElement("td"); td.textContent = text; td

      val tdRole = document.createElement("td")
      tdRole.appendChild(roleBadge(role))

      val tdAct = document.createElement("td")
      tdAct.setAttribute("style", "text-align:right")
      val delBtn = el("button", "btn-secondary")
      delBtn.setAttribute("style",
        "border-radius:6px;cursor:pointer;padding:4px 10px;font-size:12px;" +
        (if self then "opacity:.45;cursor:not-allowed" else ""))
      delBtn.textContent = if self then "Akun Anda" else "Hapus"
      delBtn.addEventListener("click", (_: dom.MouseEvent) =>
        if self then
          showToast(pageSectionRoot(), "Tidak bisa menghapus akun yang sedang login")
        else if role == Role.Admin && Database.countAdmins() <= 1 then
          showToast(pageSectionRoot(), "Minimal satu akun Admin harus tersisa")
        else
          Database.deleteUser(u.getOrElse("email", ""))
          onNavigate(Page.KelolaAkun)          // render ulang halaman dari data SQLite
      )
      tdAct.appendChild(delBtn)

      row.appendChild(cell(u.getOrElse("name", "")))
      row.appendChild(cell(u.getOrElse("email", "")))
      row.appendChild(tdRole)
      row.appendChild(cell(u.getOrElse("lab", "")))
      row.appendChild(tdAct)
      tbody.appendChild(row)

    table.appendChild(tbody); wrap.appendChild(table); sec.appendChild(wrap)
    main.appendChild(sec); main

  // Akar halaman untuk menempel toast — dicari dari document saat dibutuhkan
  private def pageSectionRoot(): Element =
    val root = document.querySelector(".page-content")
    if root != null then root.asInstanceOf[Element] else document.body

  private def roleBadge(role: Role): Element =
    val b = el("span",
      s"role-badge ${if role == Role.Admin then "role-badge-admin" else "role-badge-qgrader"}",
      role.label)
    b

  // ── Form tambah akun baru ───────────────────────────────────────────────
  private def renderAddForm(onNavigate: Page => Unit): Element =
    val panel = div("form-sidebar-panel")
    val sec   = div("session-info-block")

    sec.appendChild(el("h2", "form-section-title", "Tambah akun baru"))
    sec.appendChild(span("form-section-hint", "Langsung tersimpan ke SQLite"))

    def inputField(label: String, placeholder: String,
                   typ: String = "text"): HTMLInputElement =
      val f   = div("form-field")
      val inp = document.createElement("input").asInstanceOf[HTMLInputElement]
      inp.setAttribute("class", "form-input")
      inp.setAttribute("type", typ)
      inp.setAttribute("placeholder", placeholder)
      f.appendChild(el("label", "form-label", label))
      f.appendChild(inp); f.setAttribute("style", "margin-bottom:10px")
      // field di-append langsung ke block agar tidak nested elemen field
      sec.appendChild(f)
      inp

    val grid = div("form-grid")
    grid.setAttribute("style", "display:flex;flex-direction:column;gap:0")
    sec.appendChild(grid)

    val inName  = inputField("Nama lengkap", "misal: Budi Santoso")
    val inMail  = inputField("Email", "misal: budi@grademaster.id")
    val inPass  = inputField("Kata sandi", "minimal 6 karakter", "password")
    val inLab   = inputField("Lab", "misal: Lab 03")

    // Dropdown peran — dua role yang tersedia di sistem
    val roleField = div("form-field")
    roleField.setAttribute("style", "margin-bottom:10px")
    roleField.appendChild(el("label", "form-label", "Peran"))
    val selWrap = div("form-select-wrap")
    val sel     = document.createElement("select").asInstanceOf[HTMLSelectElement]
    sel.setAttribute("class", "form-select")
    for r <- Seq(Role.QGrader, Role.Admin) do
      val o = document.createElement("option")
      o.textContent = r.label
      o.setAttribute("value", if r == Role.Admin then "admin" else "qgrader")
      sel.appendChild(o)
    selWrap.appendChild(sel); roleField.appendChild(selWrap)
    sec.appendChild(roleField)

    val errBox = div("admin-error")
    errBox.setAttribute("style", "display:none;color:#c0392b;font-size:12px;margin-bottom:8px")
    sec.appendChild(errBox)

    val addBtn = el("button", "btn-primary")
    addBtn.setAttribute("style", "border-radius:6px")
    addBtn.innerHTML = "Tambah akun"
    addBtn.addEventListener("click", (_: dom.MouseEvent) =>
      val initials = inName.value.trim.split(" ").filter(_.nonEmpty)
        .map(_.take(1).toUpperCase).take(2).mkString
      val roleDb = if sel.value == "admin" then "admin" else "qgrader"
      val ok = Database.addUser(inName.value, inMail.value, inPass.value,
        roleDb, inLab.value, if initials.isEmpty then "??" else initials)
      if ok then
        onNavigate(Page.KelolaAkun)
      else
        errBox.textContent =
          if Database.findUser(inMail.value).isDefined then "Email sudah terdaftar."
          else "Nama, email, dan kata sandi wajib diisi."
        errBox.setAttribute("style", "display:block;color:#c0392b;font-size:12px;margin-bottom:8px")
    )
    sec.appendChild(addBtn)

    // Unduh database untuk inspeksi di luar browser
    val dlDb = el("button", "btn-secondary")
    dlDb.setAttribute("style",
      "border-radius:6px;cursor:pointer;margin-top:10px;display:block;width:100%")
    dlDb.textContent = "Unduh database (.sqlite)"
    dlDb.addEventListener("click", (_: dom.MouseEvent) =>
      Database.downloadSqlite())

    val dlSql = el("button", "btn-secondary")
    dlSql.setAttribute("style",
      "border-radius:6px;cursor:pointer;margin-top:8px;display:block;width:100%")
    dlSql.textContent = "Unduh dump SQL (.sql)"
    dlSql.addEventListener("click", (_: dom.MouseEvent) =>
      Database.downloadSqlDump())

    sec.appendChild(dlDb)
    sec.appendChild(dlSql)

    panel.appendChild(sec)
    panel

  private def showToast(root: Element, message: String): Unit =
    val t = Components.toast(message, "--:--", () => ())
    root.appendChild(t)
    dom.window.setTimeout(
      () => { if t.parentNode != null then t.parentNode.removeChild(t) }, 3000)

