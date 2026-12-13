// Entry point — menunggu DOM, lalu menginisialisasi SQLite sebelum mount UI

package controller

import model.*
import view.*
import org.scalajs.dom
import org.scalajs.dom.document

object Main:
  def main(args: Array[String]): Unit =
    if document.readyState == "loading" then   // DOM belum siap, tunggu event
      document.addEventListener("DOMContentLoaded", (_: dom.Event) => init())
    else
      init()                                   // DOM sudah siap, langsung mulai

  private def init(): Unit =
    val appEl = document.getElementById("app")
    if appEl == null then
      dom.console.error("GradeMaster: elemen #app tidak ditemukan")
    else
      // Tampilkan layar tunggu selama WASM SQLite dimuat
      appEl.innerHTML =
        """<div style="height:100vh;display:flex;align-items:center;justify-content:center;
          |font-family:system-ui;color:#5a6b5e;font-size:14px">
          |Memuat basis data SQLite...</div>""".stripMargin
      Database.init(
        () => App.mount(appEl),
        err =>
          appEl.innerHTML =
            s"""<div style="height:100vh;display:flex;flex-direction:column;gap:8px;
               |align-items:center;justify-content:center;font-family:system-ui;color:#b3541e;
               |font-size:14px;text-align:center;padding:24px">
               |<strong>Gagal memuat basis data SQLite</strong>
               |<span style="color:#888">$err</span>
               |<span style="color:#888">Periksa koneksi internet — modul sql.js dimuat dari CDN.</span>
               |</div>""".stripMargin
      )

