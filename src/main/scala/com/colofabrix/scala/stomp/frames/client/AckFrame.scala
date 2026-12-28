package com.colofabrix.scala.stomp.frames.client

import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.types.FrameHeaders

/**
 * ACK is used to acknowledge consumption of a message from a subscription using client or client-individual
 * acknowledgment.
 *
 * @param id Header matching the ack header of the MESSAGE being acknowledged.
 * @param transaction Indicates that the message acknowledgment SHOULD be part of the named transaction.
 * @param userDefinedHeaders Additional, user-defined headers.
 */
final case class AckFrame(
  id: String,
  transaction: Option[String],
  userDefinedHeaders: FrameHeaders,
) extends StompFrame

object AckFrame {

  val requiredHeaders: Set[String] =
    Set("id")

  val optionalHeaders: Set[String] =
    Set("transaction")

}
