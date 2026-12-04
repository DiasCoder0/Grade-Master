// Halaman login dua-panel — kiri branding, kanan form kredensial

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

  def render(onLoginSuccess: () => Unit): Element =
    val shell = div("login-shell")

    // ── Kiri: panel branding ───────────────────────────────────────────
    val left = div("login-left")

    val logoRow = div("login-logo-row")
    val logoIcon = div("login-logo-icon")
    val logoImg = document.createElement("img").asInstanceOf[dom.HTMLImageElement]
    logoImg.src = "./logo.png"
    logoImg.setAttribute("style", "width:22px;height:22px;object-fit:contain;display:block;filter:brightness(0) invert(1)")
    logoIcon.appendChild(logoImg)
    logoRow.appendChild(logoIcon)
    logoRow.appendChild(span("login-logo-name", "GradeMaster"))
    left.appendChild(logoRow)
    left.appendChild(span("login-logo-sub", "Penilaian Kopi Hijau"))

    left.appendChild(div("login-left-spacer"))

    val desc = div("login-left-desc")
    desc.textContent = "Sistem penilaian mutu kopi hijau berbasis standar SCA 2004 untuk Q-Grader profesional."
    left.appendChild(desc)

    left.appendChild(div("login-left-footer").also { f =>
      f.textContent = "SCA 2004 · sampel 100 g"
    })

    shell.appendChild(left)

    // ── Kanan: panel form ──────────────────────────────────────────────
    val right = div("login-right")
    val card  = div("login-card")

    card.appendChild(div("login-title").also(_.textContent = "Masuk ke sistem"))
    card.appendChild(div("login-subtitle").also(_.textContent = "Gunakan kredensial Q-Grader Anda"))

    // Kotak error (tersembunyi awalnya)
    val errorBox = div("login-error")
    errorBox.setAttribute("style", "display:none")
    val errorIcon = span("login-error-icon"); errorIcon.textContent = "⚠"
    val errorMsg  = span(""); errorMsg.textContent = "ID penilai atau kata sandi tidak sesuai."
    errorBox.appendChild(errorIcon)
    errorBox.appendChild(errorMsg)
    card.appendChild(errorBox)

    // Field: ID Penilai
    val fieldId   = div("login-field")
    fieldId.appendChild(span("login-label", "ID Penilai / Email"))
    val inputId   = document.createElement("input").asInstanceOf[HTMLInputElement]
    inputId.setAttribute("type", "text")
    inputId.setAttribute("placeholder", "misal: aulia@grademaster.id")
    inputId.setAttribute("autocomplete", "username")
    inputId.className = "login-input"
    fieldId.appendChild(inputId)
    card.appendChild(fieldId)

    // Field: Kata Sandi dengan toggle tampil/sembunyikan
    val fieldPw   = div("login-field")
    fieldPw.appendChild(span("login-label", "Kata Sandi"))
    val pwWrap    = div("login-input-wrap")
    val inputPw   = document.createElement("input").asInstanceOf[HTMLInputElement]
    inputPw.setAttribute("type", "password")
    inputPw.setAttribute("placeholder", "••••••••")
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

    pwWrap.appendChild(inputPw)
    pwWrap.appendChild(eyeBtn)
    fieldPw.appendChild(pwWrap)
    card.appendChild(fieldPw)

    // Checkbox "Ingat saya"
    val rememberLabel = document.createElement("label").asInstanceOf[dom.HTMLLabelElement]
    rememberLabel.className = "login-remember"
    val cbx = document.createElement("input").asInstanceOf[HTMLInputElement]
    cbx.setAttribute("type", "checkbox")
    rememberLabel.appendChild(cbx)
    rememberLabel.appendChild(document.createTextNode("Ingat saya di perangkat ini"))
    card.appendChild(rememberLabel)

    // Tombol Masuk
    val loginBtn = document.createElement("button").asInstanceOf[HTMLButtonElement]
    loginBtn.className = "login-btn"
    loginBtn.setAttribute("type", "button")
    loginBtn.textContent = "Masuk"
    card.appendChild(loginBtn)

    // Logika login — 600 ms loading state lalu resolve
    def attemptLogin(): Unit =
      val idVal = inputId.value.trim
      val pwVal = inputPw.value
      if idVal.isEmpty || pwVal.isEmpty then
        errorMsg.textContent = "Mohon isi ID penilai dan kata sandi."
        errorBox.setAttribute("style", "display:flex")
        inputId.classList.add("error")
        inputPw.classList.add("error")
      else
        loginBtn.disabled = true
        loginBtn.textContent = "Memeriksa..."
        errorBox.setAttribute("style", "display:none")
        inputId.classList.remove("error")
        inputPw.classList.remove("error")
        dom.window.setTimeout(
          () => {
            if AuthState.login(idVal, pwVal) then
              onLoginSuccess()
            else
              loginBtn.disabled = false
              loginBtn.textContent = "Masuk"
              errorMsg.textContent = "ID penilai atau kata sandi tidak sesuai."
              errorBox.setAttribute("style", "display:flex")
              inputId.classList.add("error")
              inputPw.classList.add("error")
          },
          600
        )

    loginBtn.addEventListener("click", (_: dom.MouseEvent) => attemptLogin())
    inputPw.addEventListener("keydown", (e: dom.KeyboardEvent) =>
      if e.key == "Enter" then attemptLogin()
    )
    inputId.addEventListener("keydown", (e: dom.KeyboardEvent) =>
      if e.key == "Enter" then inputPw.focus()
    )
    // Hapus error state saat user mulai mengetik ulang
    inputId.addEventListener("input", (_: dom.Event) =>
      inputId.classList.remove("error"); errorBox.setAttribute("style", "display:none")
    )
    inputPw.addEventListener("input", (_: dom.Event) =>
      inputPw.classList.remove("error"); errorBox.setAttribute("style", "display:none")
    )

    // Divider + link lupa sandi
    val divider = div("login-divider"); divider.textContent = "atau"
    card.appendChild(divider)

    val footerLinks = div("login-footer-links")
    val forgotLink  = span("login-link", "Lupa kata sandi?")
    forgotLink.setAttribute("style", "font-size:12.5px")
    footerLinks.appendChild(forgotLink)
    card.appendChild(footerLinks)

    val accessNote = div("login-access-note")
    accessNote.textContent = "Akses terbatas untuk Q-Grader terdaftar · Lab 02"
    card.appendChild(accessNote)

    right.appendChild(card)
    shell.appendChild(right)
    shell

  // Helper extension untuk mengurangi boilerplate
  extension (e: Element)
    private def also(f: Element => Unit): Element = { f(e); e }
