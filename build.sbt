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
      name                 := "flamenco",
      description          := "Scala STOMP Client",
      licenses             := List(License.MIT),
      organizationName     := "ColOfAbRiX",
      organizationHomepage := Some(uri("https://github.com/ColOfAbRiX")),
      developers := List(
        Developer(
          id = "ColOfAbRiX",
          name = "Fabrizio Colonna",
          email = "colofabrix@tin.it",
          url = uri("https://github.com/ColOfAbRiX"),
        ),
      ),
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
        SttpCats % Test,
      ),
    )
