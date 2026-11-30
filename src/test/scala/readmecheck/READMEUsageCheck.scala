package readmecheck

import cats.effect.IO
import com.colofabrix.scala.stomp.backends.SttpWebSocketStompBackend
import com.colofabrix.scala.stomp.client.{ StompAPI, StompProgram }
import com.colofabrix.scala.stomp.client.StompClient.*
import sttp.ws.WebSocket

/**
 * Compile-only check that the README usage snippet is valid from outside the library package
 */
object READMEUsageCheck {

  val program: StompProgram[IO, Unit] =
    for
      _ <- StompAPI.connect[IO](host = "stomp.example.org")
      _ <- StompAPI.send[IO](destination = "/queue/a", body = Some("hello"))
      _ <- StompAPI.disconnect[IO]()
    yield ()

  def run(webSocket: WebSocket[IO]): IO[Unit] =
    SttpWebSocketStompBackend
      .apply[IO](webSocket)
      .use(backend => program.runToEffect(backend))

}
