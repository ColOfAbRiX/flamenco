package com.colofabrix.scala.stomp.client

import cats.free.Free
import com.colofabrix.scala.stomp.types.*

private[stomp] transparent trait StompAPI:

  /**
   * Connect to a STOMP server
   */
  def connect[F[_]](
    host: String,
    userId: Option[String] = None,
    password: Option[String] = None,
    heartBeat: Option[HeartBeat] = None,
    headers: (String, String)*,
  ): StompProgram[F, Unit] =
    val command = StompCommand.Connect[F](host, userId, password, heartBeat, FrameHeaders.fromMap(headers.toMap))
    Free.liftF[StompCommand[F, *], Unit](command)

  /**
   * Send a payload to the STOMP server
   */
  def send[F[_]](
    destination: String,
    body: Option[String] = None,
    contentType: Option[MediaType] = None,
    transaction: Option[String] = None,
    headers: (String, String)*,
  ): StompProgram[F, Unit] =
    val command = StompCommand.Send[F](destination, body, contentType, transaction, FrameHeaders.fromMap(headers.toMap))
    Free.liftF[StompCommand[F, *], Unit](command)

  /**
   * Disconnect from a STOMP server
   */
  def disconnect[F[_]](receipt: Option[String] = None, headers: (String, String)*): StompProgram[F, Unit] =
    val command = StompCommand.Disconnect[F](receipt, FrameHeaders.fromMap(headers.toMap))
    Free.liftF[StompCommand[F, *], Unit](command)

  /**
   * Lifts an effect F[A] into the StompProgram
   */
  def liftF[F[_], A](value: F[A]): StompProgram[F, A] =
    Free.liftF[StompCommand[F, *], A](StompCommand.LiftF(value))

  /**
   * Lifts a pure value A into the StompProgram
   */
  def pure[F[_], A](value: A): StompProgram[F, A] =
    Free.liftF[StompCommand[F, *], A](StompCommand.Pure(value))

object StompAPI extends StompAPI
