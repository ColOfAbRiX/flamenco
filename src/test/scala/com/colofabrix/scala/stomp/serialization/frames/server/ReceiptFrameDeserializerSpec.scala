package com.colofabrix.scala.stomp.serialization.frames

import com.colofabrix.scala.stomp.converters.StompFrameConverters
import com.colofabrix.scala.stomp.frames.server.ReceiptFrame
import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.serialization.frames.server.given
import com.colofabrix.scala.stomp.serialization.StompDeserializer
import com.colofabrix.scala.stomp.types.FrameHeaders
import com.colofabrix.scala.stomp.utils.StompMatcher
import org.scalatest.EitherValues
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers

class ReceiptFrameDeserializerSpec extends AnyFreeSpecLike with Matchers with EitherValues {

  "The RECEIPT frame deserializer should" - {

    "deserialize a frame containing all headers" in {
      val frameLines =
        Vector(
          "RECEIPT",
          "receipt-id:receipt",
          "",
        )
      val expected = ReceiptFrame("receipt", FrameHeaders.empty)

      val actual = StompDeserializer.deserialize(linesToBytes(frameLines))

      actual.value shouldBe expected
    }

    "fail when the required header 'version' is missing" in {
      val frameLines =
        Vector(
          "RECEIPT",
          "",
        )
      val expected = "Missing one or more required headers: receipt-id"

      val actual = StompDeserializer.deserialize(linesToBytes(frameLines))

      actual.left.value shouldBe expected
    }

  }

  private def linesToBytes(lines: Seq[String]): LazyList[Byte] =
    StompFrameConverters
      .linesToStream(lines)
      .appended(StompFrame.Null.toByte)

}
