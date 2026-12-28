package com.colofabrix.scala.stomp

import cats.effect.Async
import cats.implicits.toFlatMapOps
import scala.concurrent.duration.*

/**
 * Executes and effect F and interrupts it if it doesn't complete in the specified timeout
 */
def withTimeout[F[_]: Async, A](timeout: Duration)(f: F[A]): F[A] =
  if !timeout.isFinite then
    f
  else
    val finiteTimeout = FiniteDuration.apply(timeout.toSeconds, timeout.unit)
    val timer         = Async[F].sleep(finiteTimeout)
    Async[F]
      .race(timer, f)
      .flatMap {
        case Right(x) => Async[F].pure(x)
        case Left(()) => Async[F].raiseError(new RuntimeException("Timeout occurred."))
      }
