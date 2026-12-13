lazy val root = project
  .in(file("."))
  .enablePlugins(ScalaJSPlugin)
  .settings(
    name         := "grademaster",
    scalaVersion := "3.3.3",
    scalaJSUseMainModuleInitializer := true,
    libraryDependencies +=
      "org.scala-js" %%% "scalajs-dom" % "2.8.0",

    // Setelah fastLinkJS, salin main.js ke docs/ secara otomatis
    Compile / fastLinkJS := {
      val report = (Compile / fastLinkJS).value
      val src    = (Compile / fastLinkJS / scalaJSLinkerOutputDirectory).value / "main.js"
      val dst    = baseDirectory.value / "docs" / "main.js"
      IO.copyFile(src, dst)
      sLog.value.info(s"Disalin ke docs/main.js (${dst.length / 1024} KB)")
      report
    }
  )
