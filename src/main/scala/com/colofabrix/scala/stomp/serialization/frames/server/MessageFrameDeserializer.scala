package com.colofabrix.scala.stomp.serialization.frames.server

import com.colofabrix.scala.stomp.*
import com.colofabrix.scala.stomp.frames.server.MessageFrame
import com.colofabrix.scala.stomp.serialization.HeadersOperators.*
import com.colofabrix.scala.stomp.serialization.StompDeserializer
import com.colofabrix.scala.stomp.types.FrameHeaders.*
import com.colofabrix.scala.stomp.types.MediaType

given messageFrameSerializer: StompDeserializer[MessageFrame] with {
  import MessageFrame.*

  override protected val command: String =
    "MESSAGE"

  override protected def validateHeaders(headers: Map[String, String]): StompValue[Unit] =
    val missing = requiredHeaders -- headers.keySet
    Either.cond(missing.isEmpty, (), s"Missing one or more required headers: ${missing.mkString(",")}")

  override protected def buildFrame(headers: Map[String, String], body: Option[String]): StompValue[MessageFrame] =
    for
      destination  <- getRequiredHeader(headers, "destination")
      messageId    <- getRequiredHeader(headers, "message-id")
      subscription <- getRequiredHeader(headers, "subscription")
      ack          <- getOptionalHeader(headers, "ack")
      contentType  <- getOptionalHeader(headers, "content-type")(MediaType(_))
      userDefined  <- getUserHeaders(headers, requiredHeaders ++ optionalHeaders + "content-length")
    yield
      MessageFrame(
        destination,
        messageId,
        subscription,
        ack,
        contentType,
        userDefined.asFrameHeaders,
        body.getOrElse(""),
      )
}
