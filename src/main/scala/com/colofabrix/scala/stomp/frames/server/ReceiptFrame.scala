package com.colofabrix.scala.stomp.frames.server

import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.types.FrameHeaders

/**
 * A RECEIPT frame is sent from the server to the client once a server has successfully processed a client frame that
 * requests a receipt.
 *
 * @param receiptId The value of the receipt header in the frame which this is a receipt for
 * @param userDefinedHeaders Additional, user-defined headers.
 */
final case class ReceiptFrame(
  receiptId: String,
  userDefinedHeaders: FrameHeaders,
) extends StompFrame

object ReceiptFrame {

  val requiredHeaders: Set[String] =
    Set("receipt-id")

}
