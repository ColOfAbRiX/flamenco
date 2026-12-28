package com.colofabrix.scala.stomp.frames.server

import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.types.{ FrameHeaders, HeartBeat, Server }

/**
 * Frame used to confirm the initiation of a new STOMP connection.
 *
 * @param version The version of the STOMP protocol the session will be using.
 * @param session A session identifier that uniquely identifies the session.
 * @param server A field that contains information about the STOMP server.
 * @param heartBeat The heart-beat settings.
 * @param userDefinedHeaders Additional, user-defined headers.
 */
final case class ConnectedFrame(
  version: String,
  session: Option[String],
  server: Option[Server],
  heartBeat: Option[HeartBeat],
  userDefinedHeaders: FrameHeaders,
) extends StompFrame

object ConnectedFrame {

  val requiredHeaders: Set[String] =
    Set("version")

  val optionalHeaders: Set[String] =
    Set("session", "server", "heart-beat")

}
