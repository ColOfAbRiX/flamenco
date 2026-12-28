package com.colofabrix.scala.stomp.backends

import cats.effect.Async
import cats.implicits.{ catsSyntaxApply, toFlatMapOps, toFunctorOps }
import com.colofabrix.scala.stomp.*
import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.frames.server.*
import com.colofabrix.scala.stomp.serialization.{ StompDeserializer, StompSerializer }
import com.typesafe.scalalogging.Logger
import java.util.concurrent.LinkedBlockingQueue
import scala.concurrent.duration.Duration

/**
 * Represent a medium that can send and receive STOMP frames
 */
trait StompBackend[F[_]: Async] {

  private lazy val logger: Logger = 
    Logger(getClass.getName)

  private lazy val receiveQueue: LinkedBlockingQueue[StompValue[StompFrame]] =
    new LinkedBlockingQueue[StompValue[StompFrame]](queueSize)

  private lazy val asyncMessagesQueue: LinkedBlockingQueue[StompValue[StompFrame]] =
    new LinkedBlockingQueue[StompValue[StompFrame]](queueSize)

  /**
   * Timeour for blocking calls
   */
  def timeout: Duration

  /**
   * Send a collection of bytes over the wire
   */
  protected def sendBytes(data: Iterable[Byte]): F[Unit]

  /**
   * Receive a collection bytes from the wire
   */
  protected def receiveBytes(): F[List[Byte]]

  /**
   * The size, in number of frames, of the receiving queue
   */
  protected def queueSize: Int

  /**
   * Callback function used to received asynchronous messages
   */
  protected def messageCallback(message: StompFrame): F[Unit] = Async[F].unit

  /**
   * Send a STOMP frame over the wire
   */
  final def sendFrame[A <: StompFrame: StompSerializer](frame: A): F[Unit] =
    withTimeout(timeout) {
      logger.trace(s"Sending data over the wire: $frame")
      Async[F]
        .pure(StompSerializer[A].serialize(frame))
        .flatMap(sendBytes(_))
    }

  /**
   * Returns first frame from the receive queue or None if the queue is empty
   */
  final def peekFrame(): F[Option[StompValue[StompFrame]]] =
    Async[F].pure {
      Option(receiveQueue.peek)
    }

  /**
   * Returns and remove the first available frame from the receive queue, awaiting up to a timeout if necessary
   */
  final def takeFrame(): F[StompValue[StompFrame]] =
    withTimeout(timeout) {
      Async[F].blocking(receiveQueue.take)
    }

  /**
   * Methods that receives bytes from the wire, deserializes them and puts them in the queue, one by one
   */
  private[backends] def receiver(): F[Unit] =
    fs2.Stream
      .repeatEval(receiveBytes())
      .flatMap(fs2.Stream.emits(_))
      .through(StompDeserializer.deserializeStream)
      .map { frame =>
        frame match {
          case _: Right[MessageFrame, _] =>
            logger.trace(s"Received data from the wire: $frame")
            receiveQueue.put(frame)
          case _: Right[ReceiptFrame, _] | _: Right[ConnectedFrame, _] | _: Right[ErrorFrame, _] =>
            logger.trace(s"Received data from the wire: $frame")
            receiveQueue.put(frame)
          case _ =>
            ()
        }
      }
      .compile
      .drain

  // private[backends] def callback(): F[Unit] =
  //   fs2.Stream
  //     .repeatEval(receiveQueue.peek)

}
