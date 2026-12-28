package com.colofabrix.scala.stomp.frames.client

import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.types.{ FrameHeaders, HeartBeat }

/**
 * Frame used by the client to initiate a new STOMP connection.
 *
 * @param supportedVersions The versions of the STOMP protocol the client supports.
 * @param host The name of a virtual host that the client wishes to connect to.
 * @param userIdentifier The user identifier used to authenticate against a secured STOMP server.
 * @param passcode The password used to authenticate against a secured STOMP server.
 * @param heartBeat The heart-beat settings.
 * @param userDefinedHeaders Additional, user-defined headers.
 */
final case class ConnectFrame(
  supportedVersions: Seq[String],
  host: String,
  userIdentifier: Option[String],
  passcode: Option[String],
  heartBeat: Option[HeartBeat],
  userDefinedHeaders: FrameHeaders,
) extends StompFrame

object ConnectFrame {

  val requiredHeaders: Set[String] =
    Set("accept-version", "host")

  val optionalHeaders: Set[String] =
    Set("login", "passcode", "heart-beat")

}
