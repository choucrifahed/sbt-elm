package io.finstack.sbt.elm

import java.io.File
import sbt._
import sbt.Keys._
import sbt.plugins.JvmPlugin

object ElmKeys {
  val elmMake = taskKey[Seq[File]]("Compiles Elm sources into a single JavaScript file.")
  val elmReactor = taskKey[Unit]("Runs Elm Reactor.")
  val elmRepl = taskKey[Unit]("Runs Elm REPL.")
  val elmOptions = settingKey[Seq[String]]("Additional options to pass to elm-make.")
  val elmSourceDirectory = settingKey[File]("The directory containing Elm sources.")
  val elmMainJSFile = settingKey[File]("The path to the generated main JavaScript file.")
  val elmProjectDirectory = settingKey[File]("The directory containing the Elm project file (elm.json).")
}

object SbtElm extends AutoPlugin {
  import ElmKeys._

  override def requires = JvmPlugin
  override def trigger = allRequirements

  override def projectSettings: Seq[Setting[_]] = inConfig(Assets)(Seq(
    elmSourceDirectory := (resourceDirectory in Assets).value / "elm",
    elmMainJSFile := (crossTarget in Assets).value / "elmMain.js",
    elmOptions := Seq.empty,
    elmProjectDirectory := baseDirectory.value,

    elmMake := {
      val src = elmSourceDirectory.value
      val target = elmMainJSFile.value
      val options = elmOptions.value
      val projectDir = elmProjectDirectory.value
      val cmd = Seq("elm-make") ++ options ++ Seq("-o", target.getAbsolutePath, src.getAbsolutePath)
      runProcess(cmd, projectDir)
      Seq(target)
    },

    elmReactor := {
      val src = elmSourceDirectory.value
      val projectDir = elmProjectDirectory.value
      val cmd = Seq("elm-reactor", src.getAbsolutePath)
      runProcess(cmd, projectDir)
    },

    elmRepl := {
      val src = elmSourceDirectory.value
      val projectDir = elmProjectDirectory.value
      val cmd = Seq("elm-repl", src.getAbsolutePath)
      runProcess(cmd, projectDir)
    }
  ))

  private def runProcess(cmd: Seq[String], cwd: File): Unit = {
    val process = new java.lang.ProcessBuilder(cmd: _*)
      .directory(cwd)
      .redirectOutput(java.lang.ProcessBuilder.Redirect.INHERIT)
      .redirectError(java.lang.ProcessBuilder.Redirect.INHERIT)
      .start()
    val exitCode = process.waitFor()
    if (exitCode != 0) sys.error(s"Process failed with exit code $exitCode")
  }
}
