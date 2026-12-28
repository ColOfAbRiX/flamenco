package com.colofabrix.scala.stomp.testing

import cats.effect.IO
import cats.effect.unsafe.IORuntime
import com.colofabrix.scala.stomp.backends.TCPStompBackend
import com.colofabrix.scala.stomp.client.StompClient.*
import com.colofabrix.scala.stomp.client.StompAPI
import org.scalatest.EitherValues
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers

/**
 * Template for client/server communication tests: the scripted server owns the wire replies, a real backend moves the
 * bytes, and both sides of the exchange are asserted
 */
class ScriptedStompServerSpec extends AnyFreeSpecLike with Matchers with EitherValues {

  "The client over a TCP backend should" - {

    "complete the CONNECT handshake against a scripted server" in {
      val connectedReply = "CONNECTED\nversion:1.2\n\n\u0000"

      val (result, serverFrames) =
        ScriptedStompServer
          .start(List(connectedReply))
          .use { server =>
            TCPStompBackend[IO]("127.0.0.1", server.port).use { backend =>
              for
                result     <- StompAPI.connect[IO](host = "localhost").runToEffect(backend).attempt
                serverData <- server.received
              yield
                (result, serverData)
            }
          }
          .unsafeRunSync()(IORuntime.global)

      result.isRight shouldBe true
      serverFrames.size shouldBe 1
      serverFrames.head should startWith("CONNECT\n")
      serverFrames.head should include("accept-version:1.2")
      serverFrames.head should include("host:localhost")
    }

  }

}
