package com.colofabrix.scala.stomp.backends

import cats.effect.{ Async, Resource, Spawn }
import cats.implicits.catsSyntaxApplicativeError
import com.typesafe.scalalogging.Logger

/**
 * Base trait that represents a StompBackendBuilder. StompBackend builders are used to handle the creation and
 * termination of the resources required to run a StompBackend
 */
trait StompBackendBuilder[F[_]: Async, B <: StompBackend[F]]() {

  private lazy val logger: Logger = Logger(getClass.getName)

  /**
   * Function to initialize the resources and create the backend
   */
  protected def initBackend(): F[B]

  /**
   * Function to terminate the resources used by the backend. Generic error handling on termination is provided.
   */
  protected def terminateBackend(backend: B): F[Unit]

  /**
   * Builds a new StompBackend
   */
  final def build(): Resource[F, B] =
    for
      backend <- Resource.make(safeInitBackend())(safeTerminateBackend)
      _       <- Spawn[F].background(backend.receiver())
    yield backend

  private def safeInitBackend(): F[B] =
    initBackend()
      .handleErrorWith { error =>
        logger.error("Error while opening the backend", error)
        Async[F].raiseError(new RuntimeException(s"Error while opening the backend: ${error.getMessage}", error))
      }

  private def safeTerminateBackend(backend: B): F[Unit] =
    terminateBackend(backend)
      .handleErrorWith { error =>
        logger.error("Error while closing the backend", error)
        Async[F].raiseError(new RuntimeException(s"Error while closing the backend: ${error.getMessage}", error))
      }

}
