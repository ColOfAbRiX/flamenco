package com.colofabrix.scala.stomp.serialization.frames

import com.colofabrix.scala.stomp.converters.StompFrameConverters
import com.colofabrix.scala.stomp.frames.server.ConnectedFrame
import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.serialization.frames.server.given
import com.colofabrix.scala.stomp.serialization.StompDeserializer
import com.colofabrix.scala.stomp.types.{ HeartBeat, Server }
import com.colofabrix.scala.stomp.types.FrameHeaders
import org.scalatest.EitherValues
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers

class ConnectedFrameDeserializerSpec extends AnyFreeSpecLike with Matchers with EitherValues {

  "The CONNECTED frame deserializer should" - {

    "deserialize a frame containing all headers" in {
      val frameLines =
        Vector(
          "CONNECTED",
          "heart-beat:0,0",
          "server:localhost",
          "session:#1",
          "version:1.2",
          "",
        )
      val expected =
        ConnectedFrame(
          "1.2",
          Some("#1"),
          Some(Server("localhost", None, None)),
          Some(HeartBeat(0, 0)),
          FrameHeaders.empty,
        )

      val actual = StompDeserializer.deserialize(linesToBytes(frameLines))

      actual.value shouldBe expected
    }

    "deserialize a frame containing only the required headers" in {
      val frameLines =
        Vector(
          "CONNECTED",
          "version:1.2",
          "",
        )
      val expected = ConnectedFrame("1.2", None, None, None, FrameHeaders.empty)

      val actual = StompDeserializer.deserialize(linesToBytes(frameLines))

      actual.value shouldBe expected
    }

    "fail when the required header 'version' is missing" in {
      val frameLines =
        Vector(
          "CONNECTED",
          "",
        )
      val expected = "Missing one or more required headers: version"

      val actual = StompDeserializer.deserialize(linesToBytes(frameLines))

      actual.left.value shouldBe expected
    }

  }

  private def linesToBytes(lines: Seq[String]): LazyList[Byte] =
    StompFrameConverters
      .linesToStream(lines)
      .appended(StompFrame.Null.toByte)

}
