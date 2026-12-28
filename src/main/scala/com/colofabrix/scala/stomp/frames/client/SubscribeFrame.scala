package com.colofabrix.scala.stomp.frames.client

import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.types.{ Ack, FrameHeaders }

/**
 * The SUBSCRIBE frame is used to register to listen to a given destination.
 *
 * @param destination Indicates the destination to which the client wants to subscribe
 * @param id Uniquely identify the subscription.
 * @param ack Request of acknowledgment of messages
 * @param userDefinedHeaders Additional, user-defined headers.
 */
final case class SubscribeFrame(
  destination: String,
  id: String,
  ack: Option[Ack],
  userDefinedHeaders: FrameHeaders,
) extends StompFrame
