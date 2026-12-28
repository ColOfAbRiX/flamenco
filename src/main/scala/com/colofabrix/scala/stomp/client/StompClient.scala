package com.colofabrix.scala.stomp.client

import cats.~>
import cats.effect.{ Async, Fiber }
import cats.implicits.{ catsSyntaxApplyOps, toFlatMapOps, toFunctorOps, toTraverseOps }
import com.colofabrix.scala.stomp.backends.StompBackend
import com.colofabrix.scala.stomp.frames.client.*
import com.colofabrix.scala.stomp.frames.server.*
import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.serialization.frames.client.given
import com.colofabrix.scala.stomp.StompValue
import com.typesafe.scalalogging.Logger
import scala.concurrent.duration.*

/**
 * Implementation of the STOMP protocol for the client version 1.2
 */
class StompClient[F[_]: Async] private (backend: StompBackend[F]) extends (StompCommand[F, *] ~> F[*]) {

  private case class SubscriptionId(id: String, destination: String)

  private case class ClientStatus(
    connection: ConnectionState,
    heartbeatFiber: Option[Fiber[F, Throwable, Unit]],
    subscriptions: Seq[SubscriptionId => F[Unit]],
  )

  private lazy val logger: Logger = Logger(getClass.getName)

  private val StompVersion = "1.2"

  private var state: ClientStatus =
    ClientStatus(ConnectionState.Disconnected, None, Seq.empty)

  def apply[A](fa: StompCommand[F, A]): F[A] =
    logger.trace(s"Executing STOMP command: $fa")
    fa match {
      case StompCommand.Connect(host, userIdentifier, passcode, heartBeat, headers) =>
        val frame = ConnectFrame(Seq(StompVersion), host, userIdentifier, passcode, heartBeat, headers)
        connect(frame)

      case StompCommand.Send(destination, body, contentType, transaction, headers) =>
        val frame = SendFrame(destination, contentType, transaction, headers, body)
        send(frame)

      case StompCommand.Disconnect(receipt, headers) =>
        val frame = DisconnectFrame(receipt, headers)
        disconnect(frame)

      case StompCommand.LiftF(value) =>
        value

      case StompCommand.Pure(value) =>
        Async[F].pure(value)
    }

  //  Connect  //

  private def connect(frame: ConnectFrame): F[Unit] =
    for
      _        <- ensureConnection("connect")(_ != ConnectionState.Connected)
      _        <- loggerF(_.info(s"Connecting to ${frame.host}"))
      _        <- backend.sendFrame(frame)
      response <- backend.takeFrame()
      _        <- handleConnectResponse(response)
    yield ()

  private def handleConnectResponse(frame: StompValue[StompFrame]): F[Unit] =
    frame match {
      case Right(ConnectedFrame(version: String, _, _, _, _)) =>
        setConnectionState(ConnectionState.Connected) *>
        startHeartbeat()

      case Right(ErrorFrame(message, _, _, _, body)) =>
        val prettyMsg  = message.map(x => s"Message: $x")
        val prettyDesc = body.map(x => s"Description: $x")
        val msg        = Seq(prettyMsg, prettyDesc).flatten.mkString(": ", ",", "")
        failure(s"Error while connecting$msg")

      case Right(unexpected) =>
        failure(s"Generic error while connecting, I didn't receive one of the frames I was expecting: $unexpected")

      case Left(e) =>
        failure(s"Error in frame while connecting: $e")
    }

  //  Send  //

  private def send(frame: SendFrame): F[Unit] =
    for
      _ <- ensureConnection("send")(_ == ConnectionState.Connected)
      _ <- loggerF(_.info(s"Sending data: ${frame.body}"))
      _ <- backend.sendFrame(frame)
    yield ()

  //  Disconnect  //

  private def disconnect(frame: DisconnectFrame): F[Unit] =
    for
      _ <- ensureConnection("disconnect")(_ == ConnectionState.Connected)
      _ <- loggerF(_.info("Disconnecting"))
      _ <- backend.sendFrame(frame)
      _ <- setConnectionState(ConnectionState.Disconnected)
    yield ()

  //  Heartbeat  //

  private def startHeartbeat(): F[Unit] =
    Async[F].unit

  private def waitHeartbeatTermination(): F[Unit] =
    Async[F].unit

  private def handleHeartbeat(): F[Unit] =
    Async[F].unit

  //  Support  //

  private def setConnectionState(connectionState: ConnectionState): F[Unit] =
    Async[F].delay {
      logger.info(s"Setting STOMP connection state to $connectionState")
      state = state.copy(connection = connectionState)
    }

  private def failure(text: String): F[Unit] =
    for
      _ <- setConnectionState(ConnectionState.Errored)
      _ <- loggerF(_.error(text))
      _ <- Async[F].raiseError(new RuntimeException(text))
    yield ()

  private def ensureConnection(name: String)(f: ConnectionState => Boolean): F[Unit] =
    if !f(state.connection) then
      Async[F].raiseError(new RuntimeException(s"The STOMP connection is in an invalid state for operation '$name'"))
    else
      Async[F].unit

  private def loggerF(f: Logger => Unit): F[Unit] =
    Async[F].delay(f(logger))

}

object StompClient:

  /**
   * Runs a StompProgram using a specific backend up to chosen effect F
   */
  extension [F[_]: Async, A](self: StompProgram[F, A])
    def runToEffect(backend: StompBackend[F]): F[A] =
      self.foldMap(new StompClient(backend))
