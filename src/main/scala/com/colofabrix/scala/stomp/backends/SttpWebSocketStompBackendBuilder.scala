package com.colofabrix.scala.stomp.backends

import cats.effect.Async
import cats.implicits.toFunctorOps
import com.colofabrix.scala.stomp.backends.StompBackendBuilder
import com.typesafe.scalalogging.Logger
import java.io.*
import java.net.*
import scala.concurrent.duration.Duration
import sttp.ws.WebSocket

/**
 * Builder for SttpWebSocketStompBackend
 */
private[backends] class SttpWebSocketStompBackendBuilder[F[_]: Async](websocket: WebSocket[F], timeout: Duration)
  extends StompBackendBuilder[F, SttpWebSocketStompBackend[F]] {

  private lazy val logger: Logger = Logger(getClass.getName)

  override protected def initBackend(): F[SttpWebSocketStompBackend[F]] =
    Async[F].pure {
      logger.debug(s"Opening STTP WebSocket STOMP Backend: ${websocket}")
      new SttpWebSocketStompBackend[F](websocket, timeout)
    }

  override protected def terminateBackend(backend: SttpWebSocketStompBackend[F]): F[Unit] =
    websocket
      .close()
      .map(_ => logger.debug(s"Closed STTP WebSocket STOMP Backend"))

}
