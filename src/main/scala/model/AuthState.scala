// State autentikasi — diisi setelah login validasi kredensial di SQLite

package model

case class UserProfile(
  name: String,     // nama lengkap
  email: String,    // email / ID login
  role: Role,       // peran: QGrader atau Admin
  lab: String,      // lab assignment, misal "Lab 02"
  initials: String  // 2 huruf untuk avatar
)

object AuthState:

  var isLoggedIn: Boolean              = false
  var currentUser: Option[UserProfile] = None

  // ── Hak akses per role ────────────────────────────────────────────────
  // Admin hanya boleh: Dashboard (baca-saja), Laporan, dan Kelola Akun.
  // Q-Grader memakai seluruh alur penilaian, tanpa halaman Kelola Akun.
  def isAdmin: Boolean = currentUser.exists(_.role == Role.Admin)

  def canAccess(page: Page): Boolean =
    if isAdmin then
      page == Page.Dashboard || page == Page.Laporan || page == Page.KelolaAkun
    else
      page != Page.KelolaAkun

  // ── Login — kredensial dicek ke tabel users di SQLite ─────────────────
  def login(id: String, password: String): Boolean =
    Database.findUser(id) match
      case Some(u) if u.getOrElse("password", "") == password =>
        isLoggedIn  = true
        currentUser = Some(UserProfile(
          name     = u.getOrElse("name", ""),
          email    = u.getOrElse("email", ""),
          role     = Role.fromName(u.getOrElse("role", "qgrader")),
          lab      = u.getOrElse("lab", ""),
          initials = u.getOrElse("initials", "?")
        ))
        AppState.currentPage      = Page.Dashboard
        AppState.selectedBatchId   = None
        AppState.filterTab         = "semua"
        AppState.searchQuery       = ""
        AppState.reloadAll()      // segarkan data sampel dari SQLite
        true
      case _ => false

  def logout(): Unit =
    isLoggedIn  = false
    currentUser = None

