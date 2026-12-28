package com.colofabrix.scala.stomp.backends

import cats.effect.{ Async, Resource }
import java.io.*
import scala.concurrent.duration.*

/**
 * STOMP Backend that uses java TCP sockets to send and receive bytes
 */
type TCPStompBackend[F[_]] = StreamStompBackend[F]

object TCPStompBackend {

  def apply[F[_]: Async](address: String, port: Int, timeout: Duration = 30.seconds): Resource[F, TCPStompBackend[F]] =
    new TCPStompBackendBuilder(address, port, timeout).build()

}
