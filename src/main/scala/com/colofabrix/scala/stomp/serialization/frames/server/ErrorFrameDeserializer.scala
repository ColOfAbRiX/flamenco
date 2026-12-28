package com.colofabrix.scala.stomp.serialization.frames.server

import com.colofabrix.scala.stomp.*
import com.colofabrix.scala.stomp.frames.server.ErrorFrame
import com.colofabrix.scala.stomp.serialization.HeadersOperators.*
import com.colofabrix.scala.stomp.serialization.StompDeserializer
import com.colofabrix.scala.stomp.types.FrameHeaders.*
import com.colofabrix.scala.stomp.types.MediaType

given errorFrameSerializer: StompDeserializer[ErrorFrame] with {
  import ErrorFrame.*

  override protected val command: String =
    "ERROR"

  override protected def validateHeaders(headers: Map[String, String]): StompValue[Unit] =
    Right(())

  override protected def buildFrame(headers: Map[String, String], body: Option[String]): StompValue[ErrorFrame] =
    for
      message     <- getOptionalHeader(headers, "message")
      contentType <- getOptionalHeader(headers, "content-type")(MediaType(_))
      receiptId   <- getOptionalHeader(headers, "receipt-id")
      userDefined <- getUserHeaders(headers, optionalHeaders + "content-length")
    yield
      ErrorFrame(message, contentType, receiptId, userDefined.asFrameHeaders, body)
}
