package com.colofabrix.scala.stomp.backends

import cats.effect.IO
import cats.effect.unsafe.IORuntime
import com.colofabrix.scala.stomp.frames.client.SendFrame
import com.colofabrix.scala.stomp.frames.server.MessageFrame
import com.colofabrix.scala.stomp.serialization.frames.client.given
import com.colofabrix.scala.stomp.types.FrameHeaders
import java.nio.charset.StandardCharsets
import org.scalatest.EitherValues
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers
import scala.concurrent.duration.{ DurationInt, FiniteDuration }
import sttp.ws.WebSocketFrame

/**
 * Validates that the SttpWebSocketStompBackend moves STOMP frames over an sttp WebSocket
 */
class SttpWebSocketStompBackendSpec extends AnyFreeSpecLike with Matchers with EitherValues {

  "The SttpWebSocketStompBackend should" - {

    "send a serialized STOMP frame over the websocket" in {
      val frame =
        SendFrame(
          destination = "/queue/a",
          contentType = None,
          transaction = None,
          userDefinedHeaders = FrameHeaders.empty,
          body = Some("hello queue a"),
        )

      val (sent, closed) =
        runProgram { (backend, fake) =>
          for
            _      <- backend.sendFrame(frame)
            sent   <- fake.sentFrames
            closed <- fake.isClosed
          yield
            (sent, closed)
        }

      sent should have size 1
      val wire = new String(sent.head.data, StandardCharsets.UTF_8)
      wire should startWith("SEND\n")
      wire should include("destination:/queue/a")
      wire should include("hello queue a")
      closed shouldBe false
    }

    "receive and deserialize a MESSAGE frame from the websocket" in {
      val wireFrame =
        "MESSAGE\n" +
        "destination:/queue/a\n" +
        "message-id:007\n" +
        "subscription:0\n" +
        "\n" +
        "hello queue a\u0000"

      val expected =
        MessageFrame(
          "/queue/a",
          "007",
          "0",
          None,
          None,
          FrameHeaders.empty,
          "hello queue a",
        )

      val actual =
        runProgram { (backend, fake) =>
          for
            _     <- fake.pushText(wireFrame)
            frame <- backend.takeFrame()
          yield frame
        }

      actual.value shouldBe expected
    }

    "close the websocket when the resource is released" in {
      val closed =
        FakeWebSocket
          .create[IO]
          .flatMap { fake =>
            SttpWebSocketStompBackend
              .apply[IO](fake, timeout)
              .use(_ => IO.unit) *>
              fake.isClosed
          }
          .unsafeRunSync()(IORuntime.global)

      closed shouldBe true
    }

  }

  private def runProgram[A](program: (SttpWebSocketStompBackend[IO], FakeWebSocket[IO]) => IO[A]): A =
    FakeWebSocket
      .create[IO]
      .flatMap { fake =>
        SttpWebSocketStompBackend
          .apply[IO](fake, timeout)
          .use { backend =>
            program(backend, fake)
          }
      }
      .unsafeRunSync()(IORuntime.global)

  private val timeout: FiniteDuration = 5.seconds

  private implicit class SentDataOps(frame: WebSocketFrame) {
    def data: Array[Byte] =
      frame match {
        case binary: WebSocketFrame.Binary => binary.payload
        case other                         => fail(s"Expected a binary frame but got: $other")
      }
  }

}
