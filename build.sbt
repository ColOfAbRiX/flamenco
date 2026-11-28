import sbt.*
import Dependencies.*

Global / onChangedBuildSource := ReloadOnSourceChanges
ThisBuild / scalaVersion      := "3.1.0"
ThisBuild / organization      := "com.colofabrix.scala.stomp"

addCommandAlias("styleApply", "; dixtraFormatAll")
addCommandAlias("styleCheck", "; dixtraCheckAll")

lazy val root =
  project
    .in(file("."))
    .settings(
      name               := "stomp-scala",
      description        := "Scala STOMP Client",
      scalacOptions      += "-Ykind-projector",
      dixtraOnCompile    := true,
      Test / logBuffered := false,
      Test / testOptions += Tests.Argument("-oD"),
      libraryDependencies := Seq(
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
