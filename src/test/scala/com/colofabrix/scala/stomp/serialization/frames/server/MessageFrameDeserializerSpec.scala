package com.colofabrix.scala.stomp.serialization.frames

import com.colofabrix.scala.stomp.converters.StompFrameConverters
import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.frames.server.MessageFrame
import com.colofabrix.scala.stomp.serialization.StompDeserializer
import com.colofabrix.scala.stomp.serialization.frames.server.given
import com.colofabrix.scala.stomp.types.FrameHeaders
import com.colofabrix.scala.stomp.types.MediaType
import org.scalatest.EitherValues
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers

class MessageFrameDeserializerSpec extends AnyFreeSpecLike with Matchers with EitherValues {

  "The MESSAGE frame deserializer should" - {

    "deserialize a frame containing all headers" in {
      val frameLines =
        Vector(
          "MESSAGE",
          "destination:/queue/a",
          "message-id:007",
          "subscription:0",
          "ack:12345",
          "content-type:text/plain",
          "",
          "hello queue a",
        )
      val expected =
        MessageFrame(
          "/queue/a",
          "007",
          "0",
          Some("12345"),
          Some(MediaType("text/plain").value),
          FrameHeaders.empty,
          "hello queue a",
        )

      val actual = StompDeserializer.deserialize(linesToBytes(frameLines))

      actual.value shouldBe expected
    }

    "deserialize a frame containing only the required headers" in {
      val frameLines =
        Vector(
          "MESSAGE",
          "destination:/queue/a",
          "message-id:007",
          "subscription:0",
          "",
          "hello queue a",
        )
      val expected =
        MessageFrame("/queue/a", "007", "0", None, None, FrameHeaders.empty, "hello queue a")

      val actual = StompDeserializer.deserialize(linesToBytes(frameLines))

      actual.value shouldBe expected
    }

    "deserialize a frame without a body" in {
      val frameLines =
        Vector(
          "MESSAGE",
          "destination:/queue/a",
          "message-id:007",
          "subscription:0",
          "",
        )
      val expected =
        MessageFrame("/queue/a", "007", "0", None, None, FrameHeaders.empty, "")

      val actual = StompDeserializer.deserialize(linesToBytes(frameLines))

      actual.value shouldBe expected
    }

    "collect the user defined headers" in {
      val frameLines =
        Vector(
          "MESSAGE",
          "destination:/queue/a",
          "message-id:007",
          "subscription:0",
          "user-header:user-value",
          "",
          "hello queue a",
        )
      val expected =
        MessageFrame(
          "/queue/a",
          "007",
          "0",
          None,
          None,
          FrameHeaders.fromMap(Map("user-header" -> "user-value")),
          "hello queue a",
        )

      val actual = StompDeserializer.deserialize(linesToBytes(frameLines))

      actual.value shouldBe expected
    }

    "leave out the content-length header from the user defined headers" in {
      val frameLines =
        Vector(
          "MESSAGE",
          "destination:/queue/a",
          "message-id:007",
          "subscription:0",
          "content-length:13",
          "",
          "hello queue a",
        )
      val expected =
        MessageFrame("/queue/a", "007", "0", None, None, FrameHeaders.empty, "hello queue a")

      val actual = StompDeserializer.deserialize(linesToBytes(frameLines))

      actual.value shouldBe expected
    }

    "fail when a required header is missing" in {
      val frameLines =
        Vector(
          "MESSAGE",
          "destination:/queue/a",
          "message-id:007",
          "",
          "hello queue a",
        )
      val expected = "Missing one or more required headers: subscription"

      val actual = StompDeserializer.deserialize(linesToBytes(frameLines))

      actual.left.value shouldBe expected
    }

  }

  private def linesToBytes(lines: Seq[String]): LazyList[Byte] =
    StompFrameConverters
      .linesToStream(lines)
      .appended(StompFrame.Null.toByte)

}
