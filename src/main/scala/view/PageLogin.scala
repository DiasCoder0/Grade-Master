// Halaman login — panel kiri branding + kartu demo, panel kanan form kredensial

package view

import model.*
import view.Components.*
import org.scalajs.dom
import org.scalajs.dom.{document, Element, HTMLInputElement, HTMLButtonElement}

object PageLogin:

  private val iconEyeShow: String =
    """<svg width="16" height="16" viewBox="0 0 16 16" fill="none">
      |<path d="M1 8s2.5-5 7-5 7 5 7 5-2.5 5-7 5-7-5-7-5z" stroke="currentColor" stroke-width="1.4"/>
      |<circle cx="8" cy="8" r="2.2" stroke="currentColor" stroke-width="1.4"/>
      |</svg>""".stripMargin

  private val iconEyeHide: String =
    """<svg width="16" height="16" viewBox="0 0 16 16" fill="none">
      |<path d="M1 8s2.5-5 7-5 5.5 3 6.5 5" stroke="currentColor" stroke-width="1.4" stroke-linecap="round"/>
      |<path d="M13.5 11c-1.2 1.2-2.9 2-5.5 2-4.5 0-7-5-7-5" stroke="currentColor" stroke-width="1.4" stroke-linecap="round"/>
      |<line x1="2" y1="2" x2="14" y2="14" stroke="currentColor" stroke-width="1.4" stroke-linecap="round"/>
      |</svg>""".stripMargin

  // ── SVG ikon dekoratif panel kiri ──────────────────────────────────────
  private val iconCoffeeBag: String =
    """<svg width="40" height="40" viewBox="0 0 40 40" fill="none">
      |<rect x="8" y="12" width="24" height="22" rx="3" stroke="rgba(255,215,145,0.6)" stroke-width="1.5"/>
      |<path d="M14 12V9a6 6 0 0112 0v3" stroke="rgba(255,215,145,0.6)" stroke-width="1.5" stroke-linecap="round"/>
      |<path d="M15 20h10M15 25h7" stroke="rgba(255,215,145,0.4)" stroke-width="1.3" stroke-linecap="round"/>
      |</svg>""".stripMargin

  private val iconQGrader: String =
    """<svg width="18" height="18" viewBox="0 0 18 18" fill="none">
      |<circle cx="9" cy="6" r="3.5" stroke="currentColor" stroke-width="1.4"/>
      |<path d="M2 15c0-3 3-5 7-5s7 2 7 5" stroke="currentColor" stroke-width="1.4" stroke-linecap="round"/>
      |</svg>""".stripMargin

  private val iconAdmin: String =
    """<svg width="18" height="18" viewBox="0 0 18 18" fill="none">
      |<path d="M9 2l1.8 3.6L15 6.3l-3 2.9.7 4.1L9 11.5l-3.7 1.8.7-4.1-3-2.9 4.2-.7L9 2z"
      |  stroke="currentColor" stroke-width="1.4" stroke-linejoin="round"/>
      |</svg>""".stripMargin

  def render(onLoginSuccess: () => Unit): Element =
    val shell = div("login-shell")

    // ── Panel kiri ─────────────────────────────────────────────────────
    val left = div("login-left")

    // Logo
    val logoRow  = div("login-logo-row")
    val logoIcon = div("login-logo-icon")
    val logoImg  = document.createElement("img").asInstanceOf[dom.HTMLImageElement]
    logoImg.src  = "./logo.png"
    logoImg.setAttribute("style",
      "width:22px;height:22px;object-fit:contain;display:block;filter:brightness(0) invert(1)")
    logoIcon.appendChild(logoImg)
    logoRow.appendChild(logoIcon)
    logoRow.appendChild(span("login-logo-name", "GradeMaster"))
    left.appendChild(logoRow)
    left.appendChild(span("login-logo-sub", "Penilaian Kopi Hijau"))

    // Dekorasi ikon kopi
    val deco = div("login-left-deco")
    deco.innerHTML = iconCoffeeBag
    left.appendChild(deco)

    // Teks deskripsi
    val desc = div("login-left-desc")
    desc.textContent = "Sistem penilaian mutu kopi hijau berbasis standar SCA 2004."
    left.appendChild(desc)

    // ── Kartu akun demo ────────────────────────────────────────────────
    // Referensi ke input form (akan diisi dari luar blok ini)
    // Dideklarasikan sebagai var agar closure di kartu demo bisa mengisinya
    var inputIdRef: HTMLInputElement  = null
    var inputPwRef: HTMLInputElement  = null
    var loginBtnRef: HTMLButtonElement = null

    val demoSection = div("login-demo-section")
    demoSection.appendChild(el("div", "login-demo-label", "Akun demo — klik untuk mengisi"))

    val demoCards = div("login-demo-cards")

    case class DemoAccount(
      role: String, name: String,
      email: String, password: String,
      icon: String, colorClass: String
    )

    val accounts = Seq(
      DemoAccount("Q-Grader", "Aulia Rahman",
        "aulia@grademaster.id", "grademaster2025",
        iconQGrader, "demo-card-qgrader"),
      DemoAccount("Admin", "Administrator",
        "admin@grademaster.id", "admin2025",
        iconAdmin, "demo-card-admin")
    )

    for acc <- accounts do
      val card = div(s"login-demo-card ${acc.colorClass}")

      val cardTop = div("demo-card-top")
      val iconEl  = div("demo-card-icon")
      iconEl.innerHTML = acc.icon
      cardTop.appendChild(iconEl)
      val roleTag = span("demo-card-role", acc.role)
      cardTop.appendChild(roleTag)
      card.appendChild(cardTop)

      val nameEl = div("demo-card-name"); nameEl.textContent = acc.name
      val mailEl = div("demo-card-email"); mailEl.textContent = acc.email
      card.appendChild(nameEl)
      card.appendChild(mailEl)

      val hint = div("demo-card-hint"); hint.textContent = "Klik untuk isi form"
      card.appendChild(hint)

      card.addEventListener("click", (_: dom.MouseEvent) =>
        if inputIdRef != null then
          inputIdRef.value = acc.email
          inputPwRef.value = acc.password
          // Hilangkan state error jika ada
          inputIdRef.classList.remove("error")
          inputPwRef.classList.remove("error")
          val errBox = document.querySelector(".login-error")
          if errBox != null then errBox.setAttribute("style", "display:none")
          // Animasi feedback klik
          card.classList.add("demo-card-selected")
          dom.window.setTimeout(() => card.classList.remove("demo-card-selected"), 600)
      )
      demoCards.appendChild(card)

    demoSection.appendChild(demoCards)
    left.appendChild(demoSection)

    left.appendChild(div("login-left-spacer"))

    left.appendChild(div("login-left-footer").also { f =>
      f.textContent = "SCA 2004 \u00b7 sampel 100 g"
    })

    shell.appendChild(left)

    // ── Panel kanan: form ──────────────────────────────────────────────
    val right = div("login-right")
    val card  = div("login-card")

    card.appendChild(div("login-title").also(_.textContent = "Masuk ke sistem"))
    card.appendChild(div("login-subtitle").also(_.textContent = "Gunakan akun Q-Grader atau Admin"))

    // Error box
    val errorBox  = div("login-error")
    errorBox.setAttribute("style", "display:none")
    val errorIcon = span("login-error-icon"); errorIcon.textContent = "\u26a0"
    val errorMsg  = span(""); errorMsg.textContent = "Email atau kata sandi tidak sesuai."
    errorBox.appendChild(errorIcon); errorBox.appendChild(errorMsg)
    card.appendChild(errorBox)

    // Field email
    val fieldId = div("login-field")
    fieldId.appendChild(span("login-label", "Email"))
    val inputId = document.createElement("input").asInstanceOf[HTMLInputElement]
    inputId.setAttribute("type", "text")
    inputId.setAttribute("placeholder", "misal: aulia@grademaster.id")
    inputId.setAttribute("autocomplete", "username")
    inputId.className = "login-input"
    fieldId.appendChild(inputId)
    card.appendChild(fieldId)

    // Field kata sandi
    val fieldPw = div("login-field")
    fieldPw.appendChild(span("login-label", "Kata Sandi"))
    val pwWrap  = div("login-input-wrap")
    val inputPw = document.createElement("input").asInstanceOf[HTMLInputElement]
    inputPw.setAttribute("type", "password")
    inputPw.setAttribute("placeholder", "\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022")
    inputPw.setAttribute("autocomplete", "current-password")
    inputPw.className = "login-input"
    inputPw.setAttribute("style", "padding-right:44px")

    val eyeBtn = document.createElement("button").asInstanceOf[HTMLButtonElement]
    eyeBtn.className = "login-eye-btn"
    eyeBtn.setAttribute("type", "button")
    eyeBtn.setAttribute("tabindex", "-1")
    eyeBtn.innerHTML = iconEyeShow
    var pwVisible = false
    eyeBtn.addEventListener("click", (_: dom.MouseEvent) =>
      pwVisible = !pwVisible
      inputPw.setAttribute("type", if pwVisible then "text" else "password")
      eyeBtn.innerHTML = if pwVisible then iconEyeHide else iconEyeShow
    )
    pwWrap.appendChild(inputPw); pwWrap.appendChild(eyeBtn)
    fieldPw.appendChild(pwWrap)
    card.appendChild(fieldPw)

    // Checkbox ingat saya
    val rememberLabel = document.createElement("label").asInstanceOf[dom.HTMLLabelElement]
    rememberLabel.className = "login-remember"
    val cbx = document.createElement("input").asInstanceOf[HTMLInputElement]
    cbx.setAttribute("type", "checkbox")
    rememberLabel.appendChild(cbx)
    rememberLabel.appendChild(document.createTextNode("Ingat saya di perangkat ini"))
    card.appendChild(rememberLabel)

    // Tombol masuk
    val loginBtn = document.createElement("button").asInstanceOf[HTMLButtonElement]
    loginBtn.className = "login-btn"
    loginBtn.setAttribute("type", "button")
    loginBtn.textContent = "Masuk"
    card.appendChild(loginBtn)

    // Pasang referensi agar kartu demo bisa mengisi form
    inputIdRef  = inputId
    inputPwRef  = inputPw
    loginBtnRef = loginBtn

    // Logika login
    def attemptLogin(): Unit =
      val idVal = inputId.value.trim
      val pwVal = inputPw.value
      if idVal.isEmpty || pwVal.isEmpty then
        errorMsg.textContent = "Mohon isi email dan kata sandi."
        errorBox.setAttribute("style", "display:flex")
        inputId.classList.add("error"); inputPw.classList.add("error")
      else
        loginBtn.disabled = true
        loginBtn.textContent = "Memeriksa..."
        errorBox.setAttribute("style", "display:none")
        inputId.classList.remove("error"); inputPw.classList.remove("error")
        dom.window.setTimeout(() =>
          if AuthState.login(idVal, pwVal) then onLoginSuccess()
          else
            loginBtn.disabled = false
            loginBtn.textContent = "Masuk"
            errorMsg.textContent = "Email atau kata sandi tidak sesuai."
            errorBox.setAttribute("style", "display:flex")
            inputId.classList.add("error"); inputPw.classList.add("error")
        , 500)

    loginBtn.addEventListener("click",  (_: dom.MouseEvent)   => attemptLogin())
    inputPw.addEventListener("keydown", (e: dom.KeyboardEvent) => if e.key == "Enter" then attemptLogin())
    inputId.addEventListener("keydown", (e: dom.KeyboardEvent) => if e.key == "Enter" then inputPw.focus())
    inputId.addEventListener("input",   (_: dom.Event) =>
      inputId.classList.remove("error"); errorBox.setAttribute("style", "display:none"))
    inputPw.addEventListener("input",   (_: dom.Event) =>
      inputPw.classList.remove("error"); errorBox.setAttribute("style", "display:none"))

    right.appendChild(card)
    shell.appendChild(right)
    shell

  extension (e: Element)
    private def also(f: Element => Unit): Element = { f(e); e }
