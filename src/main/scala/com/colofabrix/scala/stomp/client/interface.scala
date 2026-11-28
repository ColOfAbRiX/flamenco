package com.colofabrix.scala.stomp.client

import cats.free.Free

/**
 * A STOMP program composed of a collection of StompCommands
 */
type StompProgram[F[_], A] = Free[StompCommand[F, *], A]

/**
 * The status of the connection
 */
enum ConnectionState {
  case Disconnected
  case Connected
  case Errored
}
