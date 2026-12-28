package com.colofabrix.scala.stomp.serialization.frames.server

import com.colofabrix.scala.stomp.*
import com.colofabrix.scala.stomp.converters.HeartBeatTypeConverters.*
import com.colofabrix.scala.stomp.converters.ServerTypeConverters.*
import com.colofabrix.scala.stomp.frames.server.ConnectedFrame
import com.colofabrix.scala.stomp.serialization.HeadersOperators.*
import com.colofabrix.scala.stomp.serialization.StompDeserializer
import com.colofabrix.scala.stomp.types.FrameHeaders.*

given connectedFrameSerializer: StompDeserializer[ConnectedFrame] with {
  import ConnectedFrame.*

  override protected val command: String =
    "CONNECTED"

  override protected def escapedHeaders: Boolean =
    false

  override protected def validateHeaders(headers: Map[String, String]): StompValue[Unit] =
    val missing = requiredHeaders -- headers.keySet
    Either.cond(missing.isEmpty, (), s"Missing one or more required headers: ${missing.mkString(",")}")

  override protected def buildFrame(headers: Map[String, String], body: Option[String]): StompValue[ConnectedFrame] =
    for
      version     <- getRequiredHeader(headers, "version")
      session     <- getOptionalHeader(headers, "session")
      server      <- getOptionalHeader(headers, "server")(serverFromString)
      heartBeat   <- getOptionalHeader(headers, "heart-beat")(heartbeatFromString)
      userDefined <- getUserHeaders(headers, requiredHeaders ++ optionalHeaders + "content-length")
    yield
      ConnectedFrame(version, session, server, heartBeat, userDefined.asFrameHeaders)
}
