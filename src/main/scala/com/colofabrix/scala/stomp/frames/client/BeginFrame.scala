package com.colofabrix.scala.stomp.frames.client

import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.types.FrameHeaders

/**
 * BEGIN is used to start a transaction. Transactions in this case apply to sending and acknowledging - any messages
 * sent or acknowledged during a transaction will be processed atomically based on the transaction.
 *
 * @param transaction The transaction identifier will used for SEND, COMMIT, ABORT, ACK, and NACK frames to bind them to
 *                    the named transaction.
 * @param userDefinedHeaders Additional, user-defined headers.
 */
final case class BeginFrame(
  transaction: String,
  userDefinedHeaders: FrameHeaders,
) extends StompFrame
