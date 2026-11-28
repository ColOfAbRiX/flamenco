package com.colofabrix.scala.stomp.backends

import cats.effect.Async
import java.io.*
import java.net.*
import scala.concurrent.duration.Duration

/**
 * Builder for StreamStompBackend
 */
private[backends] class StreamStompBackendBuilder[F[_]: Async](
  inStream: InputStream,
  outStream: OutputStream,
  timeout: Duration,
) extends StompBackendBuilder[F, StreamStompBackend[F]] {

  override protected def initBackend(): F[StreamStompBackend[F]] =
    Async[F].delay {
      new StreamStompBackend[F](inStream, outStream, timeout)
    }

  override protected def terminateBackend(backend: StreamStompBackend[F]): F[Unit] =
    Async[F]
      .delay {
        backend.outStream.flush()
        backend.outStream.close()
        backend.inStream.close()
      }

}
