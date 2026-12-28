package com.colofabrix.scala.stomp.serialization.frames.client

import com.colofabrix.scala.stomp.frames.client.DisconnectFrame
import com.colofabrix.scala.stomp.serialization.HeadersOperators.*
import com.colofabrix.scala.stomp.serialization.StompSerializer
import com.colofabrix.scala.stomp.types.FrameHeaders.*

given disconnectFrameSerializer: StompSerializer[DisconnectFrame] with {
  import DisconnectFrame.*

  override protected val command: String =
    "DISCONNECT"

  override protected def headers(frame: DisconnectFrame): Map[String, String] =
    val allHeaders = Vector(setOptionalHeader("receipt", frame.receipt))

    val userDefined = frame.userDefinedHeaders.asMap -- optionalHeaders

    allHeaders
      .flatMap(_.toVector)
      .toMap
      .++(userDefined)

  override protected def body(frame: DisconnectFrame): Option[String] =
    None
}
