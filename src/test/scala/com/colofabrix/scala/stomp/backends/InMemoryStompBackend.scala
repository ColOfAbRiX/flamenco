package com.colofabrix.scala.stomp.backends

import cats.effect.{ IO, Resource }
import cats.effect.std.Queue
import com.colofabrix.scala.stomp.frames.StompFrame
import scala.concurrent.duration.{ Duration, DurationInt }

/**
 * StompBackend that keeps sent bytes in memory and reads incoming bytes from a queue
 */
final class InMemoryStompBackend private (incoming: Queue[IO, List[Byte]]) extends StompBackend[IO] {

  private val sentTextBuffer = 
    new StringBuffer()

  def timeout: Duration = 
    5.seconds

  protected def queueSize: Int = 
    10

  protected def sendBytes(data: Iterable[Byte]): IO[Unit] =
    IO(sentTextBuffer.append(new String(data.toArray, StompFrame.Charset)))

  protected def receiveBytes(): IO[List[Byte]] =
    incoming.take

  def sentText: IO[String] =
    IO(sentTextBuffer.toString)

  def pushFrame(rawFrame: String): IO[Unit] =
    incoming.offer(rawFrame.getBytes(StompFrame.Charset).toList)

}

object InMemoryStompBackend {

  def resource: Resource[IO, InMemoryStompBackend] =
    for
      incoming <- Queue.unbounded[IO, List[Byte]].toResource
      backend  <- Resource.make(IO(new InMemoryStompBackend(incoming)))(_ => IO.unit)
      _        <- backend.receiver().start.void.toResource
    yield backend

}
