package com.colofabrix.scala.stomp.frames.client

import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.types.FrameHeaders

/**
 * Frame used by the client to terminate aSTOMP connection.
 *
 * @param receipt Request the receipt
 * @param userDefinedHeaders Additional, user-defined headers.
 */
final case class DisconnectFrame(
  receipt: Option[String],
  userDefinedHeaders: FrameHeaders,
) extends StompFrame

object DisconnectFrame {

  val optionalHeaders: Set[String] =
    Set("receipt")

}
