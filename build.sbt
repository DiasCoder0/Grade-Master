lazy val root = project
  .in(file("."))
  .enablePlugins(ScalaJSPlugin)
  .settings(
    name := "grademaster",
    scalaVersion := "3.3.3",
    scalaJSUseMainModuleInitializer := true,
    libraryDependencies +=
      "org.scala-js" %%% "scalajs-dom" % "2.8.0"
  )
