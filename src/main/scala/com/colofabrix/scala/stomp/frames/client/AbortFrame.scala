package com.colofabrix.scala.stomp.frames.client

import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.types.FrameHeaders

/**
 * ABORT is used to roll back a transaction in progress.
 *
 * @param transaction Specifies the identifier of the transaction to abort.
 * @param userDefinedHeaders Additional, user-defined headers.
 */
final case class AbortFrame(
  transaction: String,
  userDefinedHeaders: FrameHeaders,
) extends StompFrame
