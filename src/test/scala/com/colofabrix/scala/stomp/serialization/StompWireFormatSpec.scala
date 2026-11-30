package com.colofabrix.scala.stomp.serialization

import com.colofabrix.scala.stomp.frames.StompFrame
import org.scalatest.EitherValues
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers

/**
 * Validates the frame parsing rules of the STOMP 1.2 specification
 */
class StompWireFormatSpec extends AnyFreeSpecLike with Matchers with EitherValues {

  "The STOMP 1.2 wire format for frame lines should" - {

    "accept LF as end-of-line" in {
      val rawFrame = "TEST\nheader-1:value-1\n\nBODY\u0000"
      val expected = RawFrame("TEST", Map("header-1" -> "value-1"), Some("BODY"))

      val actual = deserializeSingle(rawFrame)

      actual.value shouldBe expected
    }

    "accept CR followed by LF as end-of-line" in {
      val rawFrame = "TEST\r\nheader-1:value-1\r\n\r\nBODY\u0000"
      val expected = RawFrame("TEST", Map("header-1" -> "value-1"), Some("BODY"))

      val actual = deserializeSingle(rawFrame)

      actual.value shouldBe expected
    }

  }

  "The STOMP 1.2 wire format for frame terminators should" - {

    "parse the next frame when it is separated by a single EOL after the null octet" in {
      val rawFrames = "TEST\nheader-1:value-1\n\nFIRST\u0000\nTEST\nheader-1:value-1\n\nSECOND\u0000"
      val expected =
        Vector(
          Right(RawFrame("TEST", Map("header-1" -> "value-1"), Some("FIRST"))),
          Right(RawFrame("TEST", Map("header-1" -> "value-1"), Some("SECOND"))),
        )

      val actual = deserializeStream(rawFrames)

      actual shouldBe expected
    }

    "parse the next frame when it is separated by multiple EOLs after the null octet" in {
      val rawFrames = "TEST\nheader-1:value-1\n\nFIRST\u0000\n\n\nTEST\nheader-1:value-1\n\nSECOND\u0000"
      val expected =
        Vector(
          Right(RawFrame("TEST", Map("header-1" -> "value-1"), Some("FIRST"))),
          Right(RawFrame("TEST", Map("header-1" -> "value-1"), Some("SECOND"))),
        )

      val actual = deserializeStream(rawFrames)

      actual shouldBe expected
    }

    "parse a frame that is followed by EOLs at the end of the stream" in {
      val rawFrame = "TEST\nheader-1:value-1\n\nBODY\u0000\n\n"
      val expected = RawFrame("TEST", Map("header-1" -> "value-1"), Some("BODY"))

      val actual = deserializeSingle(rawFrame)

      actual.value shouldBe expected
    }

  }

  "The STOMP 1.2 value encoding of headers should" - {

    "decode the escaped colon in header values" in {
      val rawFrame = "TEST\nheader-1:a\\cb\n\n\u0000"
      val expected = Map("header-1" -> "a:b")

      val actual = deserializeSingle(rawFrame).value.headers

      actual shouldBe expected
    }

    "decode the escaped line feed in header values" in {
      val rawFrame = "TEST\nheader-1:a\\nb\n\n\u0000"
      val expected = Map("header-1" -> "a\nb")

      val actual = deserializeSingle(rawFrame).value.headers

      actual shouldBe expected
    }

    "decode the escaped carriage return in header values" in {
      val rawFrame = "TEST\nheader-1:a\\rb\n\n\u0000"
      val expected = Map("header-1" -> "a\rb")

      val actual = deserializeSingle(rawFrame).value.headers

      actual shouldBe expected
    }

    "decode the escaped backslash in header values" in {
      val rawFrame = "TEST\nheader-1:a\\\\b\n\n\u0000"
      val expected = Map("header-1" -> "a\\b")

      val actual = deserializeSingle(rawFrame).value.headers

      actual shouldBe expected
    }

    "fail on an undefined escape sequence in header values" in {
      val rawFrame = "TEST\nheader-1:a\\tb\n\n\u0000"

      val actual = deserializeSingle(rawFrame)

      actual.isLeft shouldBe true
    }

    "not trim spaces from header values" in {
      val rawFrame = "TEST\nheader-1:  padded value \n\n\u0000"
      val expected = Map("header-1" -> "  padded value ")

      val actual = deserializeSingle(rawFrame).value.headers

      actual shouldBe expected
    }

    "allow empty header values" in {
      val rawFrame = "TEST\nheader-1:\n\n\u0000"
      val expected = Map("header-1" -> "")

      val actual = deserializeSingle(rawFrame).value.headers

      actual shouldBe expected
    }

    "use the first value of repeated header entries" in {
      val rawFrame = "TEST\nheader-1:World\nheader-1:Hello\n\n\u0000"
      val expected = Map("header-1" -> "World")

      val actual = deserializeSingle(rawFrame).value.headers

      actual shouldBe expected
    }

    "preserve the case of header names" in {
      val rawFrame = "TEST\nHeader-Case:value\n\n\u0000"
      val expected = Map("Header-Case" -> "value")

      val actual = deserializeSingle(rawFrame).value.headers

      actual shouldBe expected
    }

  }

  "The STOMP 1.2 wire format in a continuous byte stream should" - {

    "parse consecutive frames separated by EOLs and CRLFs" in {
      val rawFrames = "TEST\r\nheader-1:value-1\r\n\r\nFIRST\u0000\r\n\nTEST\nheader-1:value-1\n\nSECOND\u0000"
      val expected =
        Vector(
          Right(RawFrame("TEST", Map("header-1" -> "value-1"), Some("FIRST"))),
          Right(RawFrame("TEST", Map("header-1" -> "value-1"), Some("SECOND"))),
        )

      val actual =
        fs2.Stream
          .emits(rawFrames.getBytes(StompFrame.Charset))
          .through(StompDeserializer.deserializeStream[fs2.Pure](Some(rawFrameDeserializer)))
          .map(_.map(_.asInstanceOf[RawFrame]))
          .compile
          .toList

      actual shouldBe expected
    }

  }

  private def deserializeSingle(rawFrame: String) =
    StompDeserializer
      .deserialize(rawFrame.getBytes(StompFrame.Charset).iterator, Some(rawFrameDeserializer))
      .map(_.asInstanceOf[RawFrame])

  private def deserializeStream(rawFrames: String) =
    StompDeserializer
      .deserializeStream(rawFrames.getBytes(StompFrame.Charset).iterator, Some(rawFrameDeserializer))
      .map(_.map(_.asInstanceOf[RawFrame]))
      .toVector

  private def rawFrameDeserializer: StompDeserializer[RawFrame] =
    new StompDeserializer[RawFrame] {
      override protected val command: String = "TEST"

      override protected def validateHeaders(headers: Map[String, String]): Either[String, Unit] = Right(())

      override protected def buildFrame(headers: Map[String, String], body: Option[String]): Either[String, RawFrame] =
        Right(RawFrame(command, headers, body))
    }

  private final case class RawFrame(command: String, headers: Map[String, String], body: Option[String])
    extends StompFrame

}
