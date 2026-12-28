package com.colofabrix.scala.stomp.serialization.frames.client

import com.colofabrix.scala.stomp.frames.client.ConnectFrame
import com.colofabrix.scala.stomp.serialization.HeadersOperators.*
import com.colofabrix.scala.stomp.serialization.StompSerializer
import com.colofabrix.scala.stomp.types.FrameHeaders.*

given connectFrameSerializer: StompSerializer[ConnectFrame] with {
  import ConnectFrame.*

  override protected val command: String =
    "CONNECT"

  override protected def escapeHeaders: Boolean =
    false

  override protected def headers(frame: ConnectFrame): Map[String, String] =
    val allHeaders =
      Vector(
        setRequiredHeader("accept-version", frame.supportedVersions)(_.mkString(",")),
        setRequiredHeader("host", frame.host),
        setOptionalHeader("login", frame.userIdentifier),
        setOptionalHeader("passcode", frame.passcode),
        setOptionalHeader("heart-beat", frame.heartBeat)(x => s"${x.outgoingHeartBeats},${x.incomingHeartBeats}"),
      )

    val userDefined = frame.userDefinedHeaders.asMap -- (requiredHeaders ++ optionalHeaders)

    allHeaders
      .flatMap(_.toVector)
      .toMap
      .++(userDefined)

  override protected def body(frame: ConnectFrame): Option[String] =
    None
}
