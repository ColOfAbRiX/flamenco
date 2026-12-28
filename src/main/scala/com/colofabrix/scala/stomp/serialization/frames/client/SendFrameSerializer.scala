package com.colofabrix.scala.stomp.serialization.frames.client

import com.colofabrix.scala.stomp.frames.client.SendFrame
import com.colofabrix.scala.stomp.serialization.HeadersOperators.*
import com.colofabrix.scala.stomp.serialization.StompSerializer
import com.colofabrix.scala.stomp.types.FrameHeaders.*

given sendFrameSerializer: StompSerializer[SendFrame] with {
  import SendFrame.*

  override protected val command: String =
    "SEND"

  override protected def headers(frame: SendFrame): Map[String, String] =
    val allHeaders =
      Vector(
        setRequiredHeader("destination", frame.destination),
        setOptionalHeader("content-type", frame.contentType),
        setOptionalHeader("transaction", frame.transaction),
      )

    val userDefined = frame.userDefinedHeaders.asMap -- (requiredHeaders ++ optionalHeaders)

    allHeaders
      .flatMap(_.toVector)
      .toMap
      .++(userDefined)

  override protected def body(frame: SendFrame): Option[String] =
    frame.body
}
