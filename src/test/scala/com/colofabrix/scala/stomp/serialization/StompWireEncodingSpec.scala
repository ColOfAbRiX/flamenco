package com.colofabrix.scala.stomp.serialization

import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.frames.client.{ ConnectFrame, DisconnectFrame, SendFrame }
import com.colofabrix.scala.stomp.frames.server.ErrorFrame
import com.colofabrix.scala.stomp.serialization.frames.client.given
import com.colofabrix.scala.stomp.serialization.frames.server.given
import com.colofabrix.scala.stomp.types.FrameHeaders
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers

/**
 * Validates the frame serialization rules of the STOMP 1.2 specification
 */
class StompWireEncodingSpec extends AnyFreeSpecLike with Matchers {

  "The STOMP 1.2 value encoding of serialized headers should" - {

    "escape colons in header values of frames other than CONNECT and CONNECTED" in {
      val frame = sendFrameWithHeader("note", "a:b")

      val actual = serializeFrame(frame)

      actual should include("note:a\\cb")
    }

    "escape line feeds in header values of frames other than CONNECT and CONNECTED" in {
      val frame = sendFrameWithHeader("note", "a\nb")

      val actual = serializeFrame(frame)

      actual should include("note:a\\nb")
    }

    "escape carriage returns in header values of frames other than CONNECT and CONNECTED" in {
      val frame = sendFrameWithHeader("note", "a\rb")

      val actual = serializeFrame(frame)

      actual should include("note:a\\rb")
    }

    "escape backslashes in header values of frames other than CONNECT and CONNECTED" in {
      val frame = sendFrameWithHeader("note", "a\\b")

      val actual = serializeFrame(frame)

      actual should include("note:a\\\\b")
    }

    "not escape header values of CONNECT frames" in {
      val frame =
        ConnectFrame(
          supportedVersions = Seq("1.2"),
          host = "stomp.github.org",
          userIdentifier = None,
          passcode = None,
          heartBeat = None,
          userDefinedHeaders = FrameHeaders.fromMap(Map("note" -> "a:b")),
        )

      val actual = serializeFrame(frame)

      actual should include("note:a:b")
    }

    "preserve the case of header names" in {
      val frame = sendFrameWithHeader("X-Note", "value")

      val actual = serializeFrame(frame)

      actual should include("X-Note:value")
    }

  }

  "The STOMP 1.2 content-length header should" - {

    "count the octets of the UTF-8 encoded body" in {
      val frame =
        SendFrame(
          destination = "/queue/a",
          contentType = None,
          transaction = None,
          userDefinedHeaders = FrameHeaders.empty,
          body = Some("την"),
        )

      val actual = serializeFrame(frame)

      actual should include("content-length:6")
    }

    "be included when the body contains a null octet" in {
      val frame =
        SendFrame(
          destination = "/queue/a",
          contentType = None,
          transaction = None,
          userDefinedHeaders = FrameHeaders.empty,
          body = Some("a\u0000b"),
        )

      val actual = serializeFrame(frame)

      actual should include("content-length:3")
    }

  }

  "The STOMP 1.2 frame layout produced by the serializers should" - {

    "end the frame with a single null octet" in {
      val frame =
        SendFrame(
          destination = "/queue/a",
          contentType = None,
          transaction = None,
          userDefinedHeaders = FrameHeaders.empty,
          body = Some("hello"),
        )

      val actual = serializeFrame(frame)

      actual.last shouldBe StompFrame.Null
      actual.count(_ == StompFrame.Null) shouldBe 1
    }

    "not include a body for frames that must not have one" in {
      val frame    = DisconnectFrame(receipt = None, userDefinedHeaders = FrameHeaders.empty)
      val expected = "DISCONNECT\ncontent-length:0\n\n\u0000"

      val actual = serializeFrame(frame)

      actual shouldBe expected
    }

    "write a frame that the deserializer reads back as the same frame" in {
      val expected =
        ErrorFrame(
          message = Some("malformed frame received"),
          contentType = None,
          receiptId = Some("message-12345"),
          userDefinedHeaders = FrameHeaders.empty,
          body = Some("The message did not contain a destination header."),
        )

      val serialized = StompSerializer.serialize("ERROR", errorHeaders(expected), expected.body)
      val actual     = StompDeserializer.deserialize(serialized.iterator)

      actual.map(_.asInstanceOf[ErrorFrame]) shouldBe Right(expected)
    }

  }

  private def sendFrameWithHeader(name: String, value: String): SendFrame =
    SendFrame(
      destination = "/queue/a",
      contentType = None,
      transaction = None,
      userDefinedHeaders = FrameHeaders.fromMap(Map(name -> value)),
      body = None,
    )

  private def errorHeaders(frame: ErrorFrame): Map[String, String] =
    frame.receiptId.map("receipt-id" -> _).toMap ++ frame.message.map("message" -> _).toMap

  private def serializeFrame[A <: StompFrame](frame: A)(using serializer: StompSerializer[A]): String =
    new String(serializer.serialize(frame).toArray, StompFrame.Charset)

}
