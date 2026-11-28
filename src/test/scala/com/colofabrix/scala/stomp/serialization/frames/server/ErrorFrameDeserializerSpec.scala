package com.colofabrix.scala.stomp.serialization.frames

import com.colofabrix.scala.stomp.converters.StompFrameConverters
import com.colofabrix.scala.stomp.frames.server.ErrorFrame
import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.serialization.frames.server.given
import com.colofabrix.scala.stomp.serialization.StompDeserializer
import com.colofabrix.scala.stomp.types.FrameHeaders
import com.colofabrix.scala.stomp.types.MediaType
import org.scalatest.EitherValues
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers

class ErrorFrameDeserializerSpec extends AnyFreeSpecLike with Matchers with EitherValues {

  "The ERROR frame deserializer should" - {

    "deserialize a frame containing all headers" in {
      val frameLines =
        Vector(
          "ERROR",
          "content-type:text/plain",
          "message:Error message",
          "receipt-id:receipt",
          "",
          "the-body",
        )
      val expected =
        ErrorFrame(
          Some("Error message"),
          Some(MediaType("text/plain").value),
          Some("receipt"),
          FrameHeaders.empty,
          Some("the-body"),
        )

      val actual = StompDeserializer.deserialize(linesToBytes(frameLines))

      actual.value shouldBe expected
    }

    "deserialize a frame containing only the required headers" in {
      val frameLines =
        Vector(
          "ERROR",
          "",
          "the-body",
        )
      val expected = ErrorFrame(None, None, None, FrameHeaders.empty, Some("the-body"))

      val actual = StompDeserializer.deserialize(linesToBytes(frameLines))

      actual.value shouldBe expected
    }

  }

  private def linesToBytes(lines: Seq[String]): LazyList[Byte] =
    StompFrameConverters
      .linesToStream(lines)
      .appended(StompFrame.Null.toByte)

}
