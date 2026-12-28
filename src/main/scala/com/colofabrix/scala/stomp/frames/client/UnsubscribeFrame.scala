package com.colofabrix.scala.stomp.frames.client

import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.types.FrameHeaders

/**
 * The UNSUBSCRIBE frame is used to remove an existing subscription.
 *
 * @param id Uniquely identify the subscription.
 * @param userDefinedHeaders Additional, user-defined headers.
 */
final case class UnsubscribeFrame(
  id: String,
  userDefinedHeaders: FrameHeaders,
) extends StompFrame
