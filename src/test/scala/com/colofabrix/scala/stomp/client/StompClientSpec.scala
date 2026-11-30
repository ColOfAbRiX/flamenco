package com.colofabrix.scala.stomp.client

import cats.effect.IO
import cats.effect.unsafe.IORuntime
import com.colofabrix.scala.stomp.backends.InMemoryStompBackend
import com.colofabrix.scala.stomp.client.StompClient.*
import org.scalatest.EitherValues
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers

/**
 * Validates the client behavior defined by the STOMP 1.2 specification
 */
class StompClientSpec extends AnyFreeSpecLike with Matchers with EitherValues {

  "The STOMP client CONNECT handshake should" - {

    "send a CONNECT frame with accept-version and host as required by the specification" in {
      val program = StompAPI.connect[IO](host = "stomp.github.org")

      val (result, sent) = runProgram(Seq(connectedFrame("1.2")), program)

      result.isRight shouldBe true
      sent should startWith("CONNECT\n")
      sent should include("accept-version:1.2")
      sent should include("host:stomp.github.org")
    }

    "fail when the server replies with an ERROR frame" in {
      val program = StompAPI.connect[IO](host = "stomp.github.org")

      val (result, _) = runProgram(Seq(errorFrame("malformed frame received")), program)

      result.isLeft shouldBe true
      result.left.value.getMessage should include("Error while connecting")
    }

    "fail when the server replies with a frame other than CONNECTED or ERROR" in {
      val program = StompAPI.connect[IO](host = "stomp.github.org")

      val (result, _) = runProgram(Seq(receiptFrame("77")), program)

      result.isLeft shouldBe true
    }

    "fail when the client is already connected" in {
      val program =
        for
          _ <- StompAPI.connect[IO](host = "stomp.github.org")
          _ <- StompAPI.connect[IO](host = "stomp.github.org")
        yield ()

      val (result, _) = runProgram(Seq(connectedFrame("1.2")), program)

      result.isLeft shouldBe true
    }

  }

  "The STOMP client SEND frame should" - {

    "fail when the client is not connected" in {
      val program = StompAPI.send[IO](destination = "/queue/a", body = Some("hello"))

      val (result, _) = runProgram(Seq.empty, program)

      result.isLeft shouldBe true
    }

    "carry the destination and the body when the client is connected" in {
      val program =
        for
          _ <- StompAPI.connect[IO](host = "stomp.github.org")
          _ <- StompAPI.send[IO](destination = "/queue/a", body = Some("hello"))
        yield ()

      val (result, sent) = runProgram(Seq(connectedFrame("1.2")), program)

      result.isRight shouldBe true
      sent should include("SEND\n")
      sent should include("destination:/queue/a")
      sent should endWith("hello\u0000")
    }

  }

  "The STOMP client DISCONNECT frame should" - {

    "be sent when the client is connected" in {
      val program =
        for
          _ <- StompAPI.connect[IO](host = "stomp.github.org")
          _ <- StompAPI.disconnect[IO]()
        yield ()

      val (result, sent) = runProgram(Seq(connectedFrame("1.2")), program)

      result.isRight shouldBe true
      sent should include("DISCONNECT\n")
    }

    "fail when the client is not connected" in {
      val program = StompAPI.disconnect[IO]()

      val (result, _) = runProgram(Seq.empty, program)

      result.isLeft shouldBe true
    }

    "prevent any further frame from being sent" in {
      val program =
        for
          _ <- StompAPI.connect[IO](host = "stomp.github.org")
          _ <- StompAPI.disconnect[IO]()
          _ <- StompAPI.send[IO](destination = "/queue/a", body = Some("hello"))
        yield ()

      val (result, _) = runProgram(Seq(connectedFrame("1.2")), program)

      result.isLeft shouldBe true
    }

  }

  private def runProgram(incoming: Seq[String], program: StompProgram[IO, Unit]): (Either[Throwable, Unit], String) =
    InMemoryStompBackend
      .resource
      .use { backend =>
        for
          _      <- incoming.foldLeft(IO.unit)((sent, frame) => sent *> backend.pushFrame(frame))
          result <- program.runToEffect(backend).attempt
          sent   <- backend.sentText
        yield
          (result, sent)
      }
      .unsafeRunSync()(IORuntime.global)

  private def connectedFrame(version: String): String =
    s"CONNECTED\nversion:$version\n\n\u0000"

  private def errorFrame(message: String): String =
    s"ERROR\nmessage:$message\n\n\u0000"

  private def receiptFrame(receiptId: String): String =
    s"RECEIPT\nreceipt-id:$receiptId\n\n\u0000"

}
