package com.colofabrix.scala.stomp.frames.client

import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.types.{ FrameHeaders, MediaType }

/**
 * Frame used by the client to initiate a new STOMP connection.
 *
 * @param destination Indicates where to send the message.
 * @param contentType MIME content type of the body of this message.
 * @param transaction Allows for transactional sends.
 * @param userDefinedHeaders Additional, user-defined headers.
 * @param body The content to be delivered to the server.
 */
final case class SendFrame(
  destination: String,
  contentType: Option[MediaType],
  transaction: Option[String],
  userDefinedHeaders: FrameHeaders,
  body: Option[String],
) extends StompFrame

object SendFrame {

  val requiredHeaders: Set[String] =
    Set("destination")

  val optionalHeaders: Set[String] =
    Set("content-type", "transaction")

}
