package com.colofabrix.scala.stomp.frames.server

import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.types.{ FrameHeaders, MediaType }

/**
 * The server MAY send ERROR frames if something goes wrong. In this case, it MUST then close the connection just after
 * sending the ERROR frame. See the next section about connection lingering.
 *
 * @param message Short description of the error.
 * @param contentType MIME content type of the body of this message.
 * @param receiptId The value of the receipt header in the frame which this is a receipt for.
 * @param userDefinedHeaders Additional, user-defined headers.
 * @param body The content to be delivered to the server.
 */
final case class ErrorFrame(
  message: Option[String],
  contentType: Option[MediaType],
  receiptId: Option[String],
  userDefinedHeaders: FrameHeaders,
  body: Option[String],
) extends StompFrame

object ErrorFrame {

  val optionalHeaders: Set[String] =
    Set("message", "content-type", "receipt-id")

}
