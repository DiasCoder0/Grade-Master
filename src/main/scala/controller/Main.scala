// Entry point — dipanggil otomatis oleh Scala.js runtime saat browser memuat main.js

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
      init()                                   // DOM sudah siap, langsung mount

  private def init(): Unit =
    val appEl = document.getElementById("app")
    if appEl != null then App.mount(appEl)
    else dom.console.error("GradeMaster: elemen #app tidak ditemukan")
