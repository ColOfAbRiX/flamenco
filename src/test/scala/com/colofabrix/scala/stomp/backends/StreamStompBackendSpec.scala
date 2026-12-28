package com.colofabrix.scala.stomp.backends

import com.colofabrix.scala.stomp.converters.StompFrameConverters
import com.colofabrix.scala.stomp.frames.StompFrame
import org.scalatest.EitherValues
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers
import java.io.*
import cats.effect.IO
import cats.effect.implicits.*
import concurrent.duration.*

class StreamStompBackendSpec extends AnyFreeSpecLike with Matchers with EitherValues {
  val runtime = cats.effect.unsafe.IORuntime.global

  "The StreamStompBackendSpec" - {

    "should do something I haven't yet figure out" in {
      val frameLines =
        Vector(
          Vector(
            "CONNECTED",
            "version:1.2",
            "",
          ),
          Vector(
            "UNKNOWN",
            "receipt-id:receipt",
            "",
          ),
          Vector(
            "RECEIPT",
            "receipt-id:receipt",
            "",
          ),
        )

      val is = new ByteArrayInputStream(framesToBytes(frameLines).toArray)
      val os = new ByteArrayOutputStream()

      StreamStompBackend
        .apply[IO](is, os)
        .use { backend =>
          for
            _ <- IO.sleep(1.second)
            a <- backend.peekFrame()
            _  = println(s"a: ${a}")
            b <- backend.takeFrame()
            _  = println(s"b: ${b}")
            c <- backend.takeFrame()
            _  = println(s"c: ${c}")
            d <- backend.peekFrame()
            _  = println(s"c: ${d}")
          yield ()
        }
        .unsafeRunSync()(runtime)

      val actual = StompFrameConverters.bytesToString(os.toByteArray)

      println(actual)
    }

  }

  private def linesToBytes(lines: Seq[String]): Seq[Byte] =
    StompFrameConverters
      .linesToStream(lines)
      .appended(StompFrame.Null.toByte)

  private def framesToBytes(frames: Seq[Seq[String]]): Seq[Byte] =
    frames.flatMap(linesToBytes)
}
