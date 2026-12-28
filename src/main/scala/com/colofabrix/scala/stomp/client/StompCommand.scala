package com.colofabrix.scala.stomp.client

import com.colofabrix.scala.stomp.frames.client.*
import com.colofabrix.scala.stomp.types.*
import com.colofabrix.scala.stomp.frames.StompFrame

private[stomp] enum StompCommand[E[_], U] {
  case Connect[
      F[_]
    ](host: String, userId: Option[String], passcode: Option[String], heartBeat: Option[HeartBeat],
      headers: FrameHeaders,
    ) extends StompCommand[F, Unit]

  case Send[
      F[_]
    ](destination: String, body: Option[String], contentType: Option[MediaType], transaction: Option[String],
      userDefinedHeaders: FrameHeaders,
    ) extends StompCommand[F, Unit]

  case Disconnect[F[_]](receipt: Option[String], headers: FrameHeaders) extends StompCommand[F, Unit]

  case LiftF[F[_], A](value: F[A]) extends StompCommand[F, A]

  case Pure[F[_], A](value: A) extends StompCommand[F, A]
}
