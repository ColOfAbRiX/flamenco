package com.colofabrix.scala.stomp.backends

import cats.effect.{ Async, Resource }
import cats.implicits.toFlatMapOps
import java.io.{ InputStream, OutputStream }
import scala.concurrent.duration.{ Duration, DurationInt }

/**
 * STOMP Backend that uses java Streams to send and receive bytes
 */
class StreamStompBackend[F[_]: Async] private[backends] (
  val inStream: InputStream,
  val outStream: OutputStream,
  val timeout: Duration,
) extends StompBackend[F] {

  override protected val queueSize: Int = 10

  override protected def sendBytes(data: Iterable[Byte]): F[Unit] =
    Async[F].interruptible {
      outStream.write(data.toArray)
      outStream.flush()
    }

  override protected def receiveBytes(): F[List[Byte]] =
    Async[F]
      .interruptible(inStream.read.toByte)
      .flatMap { byte =>
        if byte != -1 then Async[F].pure(List(byte))
        else Async[F].raiseError(new RuntimeException("Reached the end of stream while reading"))
      }

}

object StreamStompBackend {

  def apply[F[_]: Async](
    inStream: InputStream,
    outStream: OutputStream,
    timeout: Duration = 30.seconds,
  ): Resource[F, StreamStompBackend[F]] =
    new StreamStompBackendBuilder(inStream, outStream, timeout).build()

}
