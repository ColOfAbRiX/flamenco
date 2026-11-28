package com.colofabrix.scala.stomp.frames.client

import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.types.FrameHeaders

/**
 * COMMIT is used to commit a transaction in progress.
 *
 * @param transaction Specifies the identifier of the transaction to commit.
 * @param userDefinedHeaders Additional, user-defined headers.
 */
final case class CommitFrame(
  transaction: String,
  userDefinedHeaders: FrameHeaders,
) extends StompFrame
