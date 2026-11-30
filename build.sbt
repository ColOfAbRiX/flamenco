import sbt.*
import Dependencies.*

Global / onChangedBuildSource := ReloadOnSourceChanges
ThisBuild / scalaVersion      := "3.9.0"
ThisBuild / organization      := "com.colofabrix.scala.stomp"

addCommandAlias("styleApply", "; dixtraFormatAll")
addCommandAlias("styleCheck", "; dixtraCheckAll")

lazy val root =
  project
    .in(file("."))
    .settings(
      name               := "stomp-scala",
      description        := "Scala STOMP Client",
      scalacOptions      += "-Xkind-projector",
      dixtraOnCompile    := true,
      Test / logBuffered := false,
      Test / testOptions += Tests.Argument("-oD"),
      libraryDependencies := Seq(
        "org.scala-lang" % "scala-library"    % "3.9.0",
        "org.scala-lang" % "scala3-library_3" % "3.9.0",
        CatsCore,
        CatsEffect,
        CatsFree,
        CatsKernel,
        FS2,
        LogBack,
        ScalaLogging,
        ScalaTest,
        Sttp,
      ),
    )
