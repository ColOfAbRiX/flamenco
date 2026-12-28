package com.colofabrix.scala.stomp.testing

import cats.effect.{ IO, Ref, Resource, Spawn }
import cats.implicits.{ catsSyntaxApplyOps, toFlatMapOps, toFunctorOps }
import com.colofabrix.scala.stomp.frames.StompFrame
import java.io.{ InputStream, OutputStream }
import java.net.{ InetAddress, ServerSocket, Socket }
import scala.collection.mutable

/**
 * Minimal scripted STOMP server for testing client/server communication over a loopback socket.
 *
 * Binds to a free port on the loopback interface, records every frame received from the client and replies with the
 * scripted responses in order of arrival. When the script is exhausted the server keeps recording but stops replying.
 *
 * @param responses The raw STOMP frames, as wire text, to reply with in order of arrival
 */
final class ScriptedStompServer private (
  serverSocket: ServerSocket,
  pendingResponses: Ref[IO, List[String]],
  receivedFrames: Ref[IO, Vector[String]],
) {

  /** Port the server is listening on */
  val port: Int =
    serverSocket.getLocalPort

  /** Frames received from the client, in order, without the null terminator */
  def received: IO[Vector[String]] =
    receivedFrames.get

  private def acceptLoop: IO[Unit] =
    IO
      .interruptible(serverSocket.accept())
      .flatMap(socket => handleConnection(socket).start)
      .foreverM
      .attempt
      .void

  private def handleConnection(socket: Socket): IO[Unit] =
    for
      input  <- IO.blocking(socket.getInputStream)
      output <- IO.blocking(socket.getOutputStream)
      _      <- session(input, output).attempt
      _      <- IO.blocking(socket.close())
    yield ()

  private def session(input: InputStream, output: OutputStream): IO[Unit] =
    readFrame(input).flatMap {
      case None        => IO.unit
      case Some(frame) => recordAndReply(frame, output) *> session(input, output)
    }

  private def recordAndReply(frame: Array[Byte], output: OutputStream): IO[Unit] =
    for
      _        <- receivedFrames.update(_ :+ new String(frame, StompFrame.Charset))
      response <- takeResponse()
      _        <- response.fold(IO.unit)(writeFrame(output, _))
    yield ()

  private def writeFrame(output: OutputStream, response: String): IO[Unit] =
    IO.blocking {
      output.write(response.getBytes(StompFrame.Charset))
      output.flush()
    }

  private def takeResponse(): IO[Option[String]] =
    pendingResponses.modify {
      case head :: tail => (tail, Some(head))
      case Nil          => (Nil, None)
    }

  private def readFrame(input: InputStream): IO[Option[Array[Byte]]] =
    IO.interruptible {
      val bytes = mutable.ArrayBuffer.empty[Byte]
      var next  = input.read()
      while (next != -1 && next != StompFrame.Null.toByte) {
        bytes += next.toByte
        next  = input.read()
      }
      if next == -1 && bytes.isEmpty then None
      else Some(bytes.toArray)
    }

}

object ScriptedStompServer {

  /**
   * Starts a scripted STOMP server on a free loopback port and stops it, along with its handlers, on release
   *
   * @param responses The raw STOMP frames, as wire text, to reply with in order of arrival
   */
  def start(responses: List[String]): Resource[IO, ScriptedStompServer] =
    for
      socket   <- Resource.make(IO.blocking(new ServerSocket(0, 1, InetAddress.getLoopbackAddress)))(
                    server => IO.blocking(server.close()),
                  )
      pending  <- Resource.eval(Ref.of[IO, List[String]](responses))
      received <- Resource.eval(Ref.of[IO, Vector[String]](Vector.empty))
      server    = new ScriptedStompServer(socket, pending, received)
      _        <- Spawn[IO].background(server.acceptLoop)
    yield server

}
