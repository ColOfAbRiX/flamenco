import sbt.*

/**
 * Project dependencies
 */
object Dependencies {

  lazy val CatsEffectVersion   = "3.3.0"
  lazy val CatsVersion         = "2.7.0"
  lazy val CirceVersion        = "0.14.1"
  lazy val FS2Version          = "3.2.3"
  lazy val InvitrodeVersion    = "2.0.1"
  lazy val LogBackVersion      = "1.2.7"
  lazy val Log4sVersion        = "1.8.2"
  lazy val ScalaLoggingVersion = "3.9.4"
  lazy val ScalaTestVersion    = "3.2.10"
  lazy val SttpSharedVersion   = "1.2.7"
  lazy val SttpVersion         = "3.3.17"

  lazy val CatsCore       = "org.typelevel" %% "cats-core" % CatsVersion
  lazy val CatsEffect     = "org.typelevel" %% "cats-effect" % CatsEffectVersion
  lazy val CatsKernel     = "org.typelevel" %% "cats-kernel" % CatsVersion
  lazy val CatsFree       = "org.typelevel" %% "cats-free" % CatsVersion
  lazy val CirceCore      = "io.circe" %% "circe-core" % CirceVersion
  lazy val CirceParse     = "io.circe" %% "circe-parser" % CirceVersion
  lazy val FS2            = "co.fs2" %% "fs2-core" % FS2Version
  lazy val Invitrode      = "com.maximeroussy.invitrode" % "invitrode" % InvitrodeVersion
  lazy val LogBack        = "ch.qos.logback" % "logback-classic" % LogBackVersion
  lazy val Log4s          = "org.log4s" %% "log4s" % Log4sVersion
  lazy val ScalaLogging   = "com.typesafe.scala-logging" %% "scala-logging" % ScalaLoggingVersion
  lazy val ScalaTest      = "org.scalatest" %% "scalatest" % ScalaTestVersion
  lazy val Sttp           = "com.softwaremill.sttp.client3" %% "core" % SttpVersion
  lazy val SttpFS2Backend = "com.softwaremill.sttp.client3" %% "async-http-client-backend-fs2" % SttpVersion

}
