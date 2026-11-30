# flamenco

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A STOMP 1.2 client library for Scala 3, built on cats-effect and fs2.

The protocol implementation is validated against the bundled
[STOMP 1.2 specification](stomp-specification-1.2.html) by the test suite.

## Requirements

- Scala 3.9 LTS
- JDK 17 or newer

## Status

Validated against the specification by the test suite:

- Frame wire format: headers and body parsing, `content-length`, header escaping
  (`\c`, `\n`, `\r`, `\\`), repeated headers, CR/LF line endings, frame boundaries
- CONNECT / CONNECTED, SEND, DISCONNECT, MESSAGE, RECEIPT, ERROR, ACK
- Client lifecycle: connect handshake, error handling, state guards, disconnect
- sttp WebSocket backend: send, receive and parse, close on release

Present but not yet test-covered:

- NACK serialization, TCP backend, in-memory stream backend receiver loop

Not yet implemented:

- SUBSCRIBE / UNSUBSCRIBE, transactions (BEGIN / COMMIT / ABORT)
- Heart-beating

## Usage

```scala
import cats.effect.IO
import com.colofabrix.scala.stomp.backends.SttpWebSocketStompBackend
import com.colofabrix.scala.stomp.client.StompAPI
import com.colofabrix.scala.stomp.client.StompClient.*

val program =
  for
    _ <- StompAPI.connect[IO](host = "stomp.example.org")
    _ <- StompAPI.send[IO](destination = "/queue/a", body = Some("hello"))
    _ <- StompAPI.disconnect[IO]()
  yield ()

// with an sttp WebSocket[IO] in hand
SttpWebSocketStompBackend
  .apply[IO](webSocket)
  .use(backend => program.runToEffect(backend))
```

## Building

```bash
sbt test
sbt dixtraCheckAll
```

## License

flamenco is released under an "MIT" license. See [LICENSE](LICENSE) for details.
