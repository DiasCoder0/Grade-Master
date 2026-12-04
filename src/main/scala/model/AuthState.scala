// State autentikasi — diisi setelah login berhasil

package model

case class UserProfile(
  name: String,     // nama lengkap
  role: String,     // jabatan, misal "Q-Grader"
  lab: String,      // lab assignment, misal "Lab 02"
  initials: String  // 2 huruf untuk avatar
)

object AuthState:
  var isLoggedIn: Boolean              = false
  var currentUser: Option[UserProfile] = None

  val users: Map[(String, String), UserProfile] = Map(
    ("aulia@grademaster.id", "grademaster2025") -> UserProfile("Aulia Rahman", "Q-Grader",    "Lab 02", "AR"),
    ("admin",                "admin")           -> UserProfile("Admin",        "Head Cupper", "Lab 01", "AD")
  )

  def login(id: String, password: String): Boolean =
    users.get((id.trim.toLowerCase, password)) match
      case Some(profile) => isLoggedIn = true; currentUser = Some(profile); true
      case None          => false

  def logout(): Unit =
    isLoggedIn = false; currentUser = None
