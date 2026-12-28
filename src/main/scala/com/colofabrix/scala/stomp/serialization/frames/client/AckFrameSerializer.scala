package com.colofabrix.scala.stomp.serialization.frames.client

import com.colofabrix.scala.stomp.frames.client.AckFrame
import com.colofabrix.scala.stomp.serialization.HeadersOperators.*
import com.colofabrix.scala.stomp.serialization.StompSerializer
import com.colofabrix.scala.stomp.types.FrameHeaders.*

given ackFrameSerializer: StompSerializer[AckFrame] with {
  import AckFrame.*

  override protected val command: String =
    "ACK"

  override protected def headers(frame: AckFrame): Map[String, String] =
    val allHeaders =
      Vector(
        setRequiredHeader("id", frame.id),
        setOptionalHeader("transaction", frame.transaction),
      )

    val userDefined = frame.userDefinedHeaders.asMap -- (requiredHeaders ++ optionalHeaders)

    allHeaders
      .flatMap(_.toVector)
      .toMap
      .++(userDefined)

  override protected def body(frame: AckFrame): Option[String] =
    None
}
