package com.colofabrix.scala.stomp.backends

import cats.effect.Async
import com.typesafe.scalalogging.Logger
import java.io.*
import java.net.*
import scala.concurrent.duration.Duration

/**
 * Builder for TCPStompBackend
 */
private[backends] class TCPStompBackendBuilder[F[_]: Async](address: String, port: Int, timeout: Duration)
  extends StompBackendBuilder[F, TCPStompBackend[F]] {

  private lazy val logger: Logger = Logger(getClass.getName)

  private val receiveBufferSize = 1024

  private val sendBufferSize = 1024

  override protected def initBackend(): F[TCPStompBackend[F]] =
    Async[F].delay {
      logger.debug(s"Opening TCP STOMP Backend to $address:$port")

      val socket = new Socket(address, port)

      val inStream  = new BufferedInputStream(socket.getInputStream(), receiveBufferSize)
      val outStream = new BufferedOutputStream(socket.getOutputStream(), sendBufferSize)

      new TCPStompBackend[F](inStream, outStream, timeout)
    }

  override protected def terminateBackend(backend: TCPStompBackend[F]): F[Unit] =
    Async[F]
      .delay {
        backend.inStream.close()
        backend.outStream.flush()
        backend.outStream.close()
        logger.debug(s"Closed TCP STOMP Backend")
      }

}
