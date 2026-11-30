package com.colofabrix.scala.stomp.backends

import cats.effect.{ Async, Ref }
import cats.effect.std.Queue
import cats.implicits.{ toFlatMapOps, toFunctorOps }
import java.nio.charset.StandardCharsets
import sttp.client3.impl.cats.CatsMonadAsyncError
import sttp.model.Headers
import sttp.ws.{ WebSocket, WebSocketFrame }

/**
 * In-memory WebSocket used to test the SttpWebSocketStompBackend without a network
 */
final class FakeWebSocket[F[_]: Async] private (
  incoming: Queue[F, WebSocketFrame],
  sent: Ref[F, Vector[WebSocketFrame]],
  closed: Ref[F, Boolean],
) extends WebSocket[F] {

  def receive(): F[WebSocketFrame] =
    incoming.take

  implicit def monad: sttp.monad.MonadError[F] =
    new CatsMonadAsyncError[F]

  def upgradeHeaders: Headers =
    Headers(Nil)

  def send(frame: WebSocketFrame, flush: Boolean): F[Unit] =
    sent.update(_ :+ frame)

  def isOpen(): F[Boolean] =
    closed.get.map(value => !value)

  override def close(): F[Unit] =
    closed.set(true)

  def pushText(text: String): F[Unit] =
    val payload = text.getBytes(StandardCharsets.UTF_8)
    incoming.offer(WebSocketFrame.Binary(payload, finalFragment = true, rsv = None))

  def sentFrames: F[Vector[WebSocketFrame]] =
    sent.get

  def isClosed: F[Boolean] =
    closed.get

}

object FakeWebSocket {

  def create[F[_]: Async]: F[FakeWebSocket[F]] =
    for
      incoming <- Queue.unbounded[F, WebSocketFrame]
      sent     <- Ref.of[F, Vector[WebSocketFrame]](Vector.empty)
      closed   <- Ref.of[F, Boolean](false)
    yield
      new FakeWebSocket(incoming, sent, closed)

}
