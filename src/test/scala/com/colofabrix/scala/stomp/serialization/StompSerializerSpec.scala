package com.colofabrix.scala.stomp.serialization

import com.colofabrix.scala.stomp.converters.StompFrameConverters
import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.serialization.given
import com.colofabrix.scala.stomp.serialization.StompSerializer
import com.colofabrix.scala.stomp.utils.StompMatcher
import java.nio.charset.StandardCharsets
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers
import scala.collection.immutable.Queue

class StompSerializerSpec extends AnyFreeSpecLike with Matchers with StompMatcher {

  "The StompSerializer.serialize should" - {

    "terminate the frame with the null-character" in {
      serializedValidTestFrame.last shouldBe 0.toByte
    }

    "terminate each line with the standard STOMP end-of-line" in {
      val stringified =
        new String(serializedValidTestFrame.toArray, StandardCharsets.UTF_8).split(StompFrame.EOL.toString)
      stringified should have length (8)
    }

    "encode the data using UTF-8" in {
      val expected =
        validTestFrame
          .body
          .get
          .getBytes(StandardCharsets.UTF_8)

      val actual = serializedValidTestFrame.takeRight(expected.length + 1).dropRight(1)

      actual should contain theSameElementsInOrderAs expected
    }

    "include the command as first line" in {
      val actual = asVector(serializedValidTestFrame).take(commandEndIndex).last
      actual shouldBe validTestFrame.command
    }

    "include all the headers after the command" in {
      val expected = validTestFrame.headers.map(x => s"${x._1}:${x._2}")

      val actual =
        asVector(serializedValidTestFrame)
          .take(headersEndIndex)
          .drop(commandEndIndex)
          .filterNot(_.contains("content-length"))

      actual should contain theSameElementsAs expected
    }

    "include the content-length and set it to the encoded size of the body" in {
      val expected = s"content-length:${validTestFrame.bodyLength}"

      val actual =
        asVector(serializedValidTestFrame)
          .take(headersEndIndex)
          .drop(commandEndIndex)
          .filter(_.contains("content-length"))
          .last

      actual shouldBe expected
    }

    "include the content-length and set it to zero when there is no body" in {
      val noBodyFrame = validTestFrame.copy(body = None)
      val serialized  = getSerializer(noBodyFrame).serialize(noBodyFrame)
      val expected    = s"content-length:0"

      val actual =
        asVector(serialized)
          .take(headersEndIndex)
          .drop(commandEndIndex)
          .filter(_.contains("content-length"))
          .last

      actual shouldBe expected
    }

    "have content-length as only header if there are no other headers" in {
      val noHeadersFrame = validTestFrame.copy(headers = Map.empty)
      val serialized     = getSerializer(noHeadersFrame).serialize(noHeadersFrame)
      val expected       = s"content-length:${validTestFrame.bodyLength}"

      val actual = asVector(serialized).take(commandEndIndex + 1).last

      actual shouldBe expected
    }

    "include a blank line after the headers" in {
      val actual = asVector(serializedValidTestFrame).take(blankLineEndIndex).last
      actual shouldBe empty
    }

    "include the body after the blank line" in {
      val actual =
        asVector(serializedValidTestFrame)
          .take(bodyEndIndex)
          .last
          .dropRight(1)

      actual shouldBe (validTestFrame.body.get)
    }

    "have a blank line as last line if there is no body" in {
      val noBodyFrame = validTestFrame.copy(body = None)
      val serialized  = getSerializer(noBodyFrame).serialize(noBodyFrame)
      val expected    = "optional-value-2\n\n\u0000".getBytes(StandardCharsets.UTF_8)

      val actual = serialized.takeRight(expected.length)

      actual should haveTheSameBytesAs(expected)
    }

  }

  private val validTestFrame: TestFrame =
    TestFrame(
      command = "TEST-FRAME",
      headers = Map(
        "header-1"   -> "header-value-1",
        "header-2"   -> "header-value-2",
        "optional-1" -> "optional-value-1",
        "optional-2" -> "optional-value-2",
      ),
      body = Some("\u03c4\u03b7\u03b5\u002d\u03b2\u03bf\u03b4\u03c8"), // τηε-βοδψ a.k.a. the-body
    )

  private val commandEndIndex: Int   = 1
  private val headersEndIndex: Int   = commandEndIndex + validTestFrame.headers.size + 1
  private val blankLineEndIndex: Int = headersEndIndex + 1
  private val bodyEndIndex: Int      = blankLineEndIndex + 1

  private def getSerializer(value: TestFrame = validTestFrame): StompSerializer[TestFrame] =
    new StompSerializer[TestFrame] {
      override protected val command: String =
        value.command

      override protected def headers(frame: TestFrame): Map[String, String] =
        value.headers

      override protected def body(frame: TestFrame): Option[String] =
        value.body
    }

  private val serializedValidTestFrame: Queue[Byte] =
    getSerializer(validTestFrame).serialize(validTestFrame)

  private def asVector(value: Iterable[Byte]): Vector[String] =
    StompFrameConverters
      .bytesToString(value)
      .split(StompFrame.EOL.toString, -1)
      .toVector

}
