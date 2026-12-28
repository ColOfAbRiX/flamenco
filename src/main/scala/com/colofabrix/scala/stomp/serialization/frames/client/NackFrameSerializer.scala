package com.colofabrix.scala.stomp.serialization.frames.client

import com.colofabrix.scala.stomp.frames.client.NackFrame
import com.colofabrix.scala.stomp.serialization.HeadersOperators.*
import com.colofabrix.scala.stomp.serialization.StompSerializer
import com.colofabrix.scala.stomp.types.FrameHeaders.*

given nackFrameSerializer: StompSerializer[NackFrame] with {
  import NackFrame.*

  override protected val command: String =
    "NACK"

  override protected def headers(frame: NackFrame): Map[String, String] =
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

  override protected def body(frame: NackFrame): Option[String] =
    None
}
