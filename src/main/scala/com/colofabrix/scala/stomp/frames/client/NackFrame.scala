package com.colofabrix.scala.stomp.frames.client

import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.types.FrameHeaders

/**
 * NACK is the opposite of ACK. It is used to tell the server that the client did not consume the message.
 *
 * @param id Header matching the ack header of the MESSAGE being acknowledged.
 * @param transaction Indicates that the message acknowledgment SHOULD be part of the named transaction.
 * @param userDefinedHeaders Additional, user-defined headers.
 */
final case class NackFrame(
  id: String,
  transaction: Option[String],
  userDefinedHeaders: FrameHeaders,
) extends StompFrame

object NackFrame {

  val requiredHeaders: Set[String] =
    Set("id")

  val optionalHeaders: Set[String] =
    Set("transaction")

}
