package com.colofabrix.scala.stomp.client

import cats.implicits.{ catsSyntaxApplicativeError, toFlatMapOps, toFunctorOps }
import cats.effect.{ Async, Resource }
import cats.effect.std.Semaphore

class AtomicReference[F[_]: Async, A] private (semaphore: Semaphore[F], private val value: A) {

  def accessF[B](f: A => F[B]): F[AtomicReference[F, B]] =
    Resource
      .make(semaphore.acquire)(_ => semaphore.release)
      .use { _ =>
        f(value).map(new AtomicReference(semaphore, _))
      }

  def read: F[A] =
    Async[F].delay(value)

}

object AtomicReference {

  def apply[F[_]: Async, A](a: A): F[AtomicReference[F, A]] =
    for
      semaphore <- Semaphore[F](1)
      result     = new AtomicReference(semaphore, a)
    yield result

  extension [F[_]: Async, A](self: F[AtomicReference[F, A]]) {
    def accessF[B](f: A => F[B]): F[AtomicReference[F, B]] =
      for
        ref    <- self
        result <- ref.accessF(f)
      yield result

    def access[B](f: A => B): F[AtomicReference[F, B]] =
      accessF(a => Async[F].pure(f(a)))

    def flatMapValue[B](f: A => F[B]): F[B] =
      for
        ref    <- self
        value  <- ref.read
        result <- f(value)
      yield result
  }

}
