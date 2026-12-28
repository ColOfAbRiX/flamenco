package com.colofabrix.scala.stomp.backends

import cats.effect.{ Async, Resource }
import cats.Functor
import cats.implicits.toFunctorOps
import com.colofabrix.scala.stomp.backends.StompBackend
import java.io.*
import scala.concurrent.duration.*
import sttp.ws.WebSocket

/**
 * STOMP Backend that uses Sttp Web to send and receive bytes
 */
class SttpWebSocketStompBackend[F[_]: Async] private[backends] (val ws: WebSocket[F], val timeout: Duration)
  extends StompBackend[F] {

  override protected def queueSize: Int =
    10

  override protected def sendBytes(data: Iterable[Byte]): F[Unit] =
    ws.sendBinary(data.toArray)

  override protected def receiveBytes(): F[List[Byte]] =
    ws.receiveBinary(true).map(_.toList)

}

object SttpWebSocketStompBackend {

  def apply[F[_]: Async](ws: WebSocket[F], timeout: Duration = 30.seconds): Resource[F, SttpWebSocketStompBackend[F]] =
    new SttpWebSocketStompBackendBuilder(ws, timeout).build()

}
