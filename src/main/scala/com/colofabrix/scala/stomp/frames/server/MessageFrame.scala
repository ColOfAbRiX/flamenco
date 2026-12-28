package com.colofabrix.scala.stomp.frames.server

import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.types.{ FrameHeaders, MediaType }

/**
 * MESSAGE frames are used to convey messages from subscriptions to the client.
 *
 * @param destination Header indicating the destination the message was sent to.
 * @param messageId Unique identifier for the message.
 * @param subscription Header matching the identifier of the subscription that is receiving the message.
 * @param ack Subscription acknowledgment.
 * @param contentType MIME content type of the body of this message.
 * @param userDefinedHeaders Additional, user-defined headers.
 * @param body The content to be delivered to the server.
 */
final case class MessageFrame(
  destination: String,
  messageId: String,
  subscription: String,
  ack: Option[String],
  contentType: Option[MediaType],
  userDefinedHeaders: FrameHeaders,
  body: String,
) extends StompFrame

object MessageFrame {
  val requiredHeaders: Set[String] =
    Set("destination", "message-id", "subscription")

  val optionalHeaders: Set[String] =
    Set("ack", "content-type")
}
