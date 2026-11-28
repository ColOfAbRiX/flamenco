package com.colofabrix.scala.stomp.serialization

import com.colofabrix.scala.stomp.*
import com.colofabrix.scala.stomp.converters.GenericHeaderConverters
import com.colofabrix.scala.stomp.converters.StompFrameConverters
import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.serialization.given
import com.colofabrix.scala.stomp.serialization.StompDeserializer
import com.colofabrix.scala.stomp.serialization.TestFrame.*
import com.colofabrix.scala.stomp.utils.StompMatcher
import java.nio.charset.StandardCharsets
import org.scalatest.EitherValues
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers

class StompDeserializerSpec extends AnyFreeSpecLike with Matchers with EitherValues with StompMatcher {

  "The StompDeserializer used with a single-frame Iterator should" - {

    "create a StompFrame when using valid bytes data" in {
      val actual = deserializeSingle(linesToIterator(frameAsLines()).iterator)
      actual.value shouldBe validTestFrame
    }

    "create a StompFrame when there are no headers" in {
      val noHeadersFrame = validTestFrame.copy(headers = Map.empty)
      val deserializer   = getDeserializer(noHeadersFrame)

      val actual = deserializeSingle(linesToIterator(frameAsLines(noHeadersFrame)).iterator, deserializer)

      actual.value shouldBe noHeadersFrame
    }

    "create a StompFrame when there is no body" in {
      val noBodyFrame  = validTestFrame.copy(body = None)
      val deserializer = getDeserializer(noBodyFrame)

      val actual = deserializeSingle(linesToIterator(frameAsLines(noBodyFrame)).iterator, deserializer)

      actual.value should beTheSameFrameAs(noBodyFrame)
    }

    "create a StompFrame when there is no headers and no body" in {
      val noBodyAndHeadersFrame = validTestFrame.copy(headers = Map.empty, body = None)
      val deserializer          = getDeserializer(noBodyAndHeadersFrame)

      val actual = deserializeSingle(linesToIterator(frameAsLines(noBodyAndHeadersFrame)).iterator, deserializer)

      actual.value should beTheSameFrameAs(noBodyAndHeadersFrame)
    }

    "read the body up to the null-terminator when content-length is set to zero" in {
      val headersWithBodyLength = validTestFrame.headers + ("content-length" -> "0")
      val frameWithZeroCL       = validTestFrame.copy(headers = headersWithBodyLength)
      val deserializer          = getDeserializer(frameWithZeroCL)

      val actual = deserializeSingle(linesToIterator(frameAsLines(frameWithZeroCL)).iterator, deserializer)

      actual.value.body shouldBe validTestFrame.body
    }

    "read content-length bytes of body when the body itself contains the null-terminator" in {
      val bodyWithNull =
        validTestFrame
          .body
          .get
          .patch(2, StompFrame.Null.toString, 0)
      val bodyLength = bodyWithNull.getBytes(StompFrame.Charset).length

      val headersWithBodyLength = validTestFrame.headers + ("content-length" -> bodyLength.toString)
      val frameWithNullInBody   = validTestFrame.copy(headers = headersWithBodyLength, body = Some(bodyWithNull))
      val deserializer          = getDeserializer(frameWithNullInBody)

      val actual = deserializeSingle(linesToIterator(frameAsLines(frameWithNullInBody)).iterator, deserializer)

      actual.value.body.get shouldBe bodyWithNull
    }

    "ignore the bytes after content-length when the body is longer than the content-length" in {
      val body       = validTestFrame.body.get
      val longerBody = body + " and some more content"
      val bodyLength = body.getBytes(StompFrame.Charset).length

      val headersWithBodyLength = validTestFrame.headers + ("content-length" -> bodyLength.toString)
      val frameWithLongerBody   = validTestFrame.copy(headers = headersWithBodyLength, body = Some(longerBody))
      val deserializer          = getDeserializer(frameWithLongerBody)

      val actual = deserializeSingle(linesToIterator(frameAsLines(frameWithLongerBody)).iterator, deserializer)

      actual.value.body shouldBe validTestFrame.body
    }

    "read a body that contains EOL" in {
      val bodyWithEol        = validTestFrame.body.map(_.patch(2, StompFrame.EOL.toString, 0))
      val frameWithEolInBody = validTestFrame.copy(body = bodyWithEol)
      val deserializer       = getDeserializer(frameWithEolInBody)

      val actual = deserializeSingle(linesToIterator(frameAsLines(frameWithEolInBody)).iterator, deserializer)

      actual.value.body shouldBe bodyWithEol
    }

    "stop processing a frame after the null-terminator" in {
      val frameBytes    = linesToIterator(frameAsLines())
      val longerRawData = frameBytes.appended('A'.toByte)

      val actual = deserializeSingle(longerRawData.iterator)

      actual.value should beTheSameFrameAs(validTestFrame)
    }

    "fail when given an empty frame" in {
      val expected = "The command '' is not a valid or supported STOMP command."

      val actual = deserializeSingle(linesToIterator(Vector.empty).iterator)

      actual.left.value shouldBe expected
    }

    "fail when the null-terminator character is missing and the frame's body matches content-length" in {
      val expected = "The STOMP frame is not complete, stopped when parsing the 'Body' section."

      val bytesWithNoTerminator = linesToIterator(frameAsLines()).dropRight(1)
      val actual                = deserializeSingle(bytesWithNoTerminator.iterator)

      actual.left.value shouldBe expected
    }

    "fail when the null-terminator character is missing and the frame's body is longer than content-length" in {
      val body       = validTestFrame.body.get
      val longerBody = body + " and some more content"
      val bodyLength = body.getBytes(StompFrame.Charset).length

      val headersWithBodyLength = validTestFrame.headers + ("content-length" -> bodyLength.toString)
      val frameWithLongerBody   = validTestFrame.copy(headers = headersWithBodyLength, body = Some(longerBody))
      val deserializer          = getDeserializer(frameWithLongerBody)
      val bytesWithLongerBody   = linesToIterator(frameAsLines(frameWithLongerBody)).dropRight(1)

      val expected = "The STOMP frame is not complete, stopped when parsing the 'OverflownBody' section."

      val actual = deserializeSingle(bytesWithLongerBody.iterator, deserializer)

      actual.left.value shouldBe expected
    }

    "fail when the deserializer is given the wrong command" in {
      val wrongCommandTestData =
        Vector(
          "UNKNOWN",
          "header-1:header-value-1",
          "optional-2:optional-value-2",
          "",
          "\u03c4\u03b7\u03b5\u002d\u03b2\u03bf\u03b4\u03c8",
        )
      val expected = "The command 'UNKNOWN' is not a valid or supported STOMP command."

      val actual = deserializeSingle(linesToIterator(wrongCommandTestData).iterator)

      actual.left.value shouldBe expected
    }

    "fail when header validation fails" in {
      val deserializer = getDeserializer(validTestFrame, headersError = true)
      val expected     = "HEADER ERROR!"

      val actual = deserializeSingle(linesToIterator(frameAsLines()).iterator, deserializer)

      actual.left.value shouldBe expected
    }

    "fail when the blank line is missing" in {
      val missingBlankLineTestData =
        Vector(
          "TEST",
          "header-1:header-value-1",
          "optional-2:optional-value-2",
          "\u03c4\u03b7\u03b5\u002d\u03b2\u03bf\u03b4\u03c8",
        )
      val expected = "The STOMP frame is not complete, stopped when parsing the 'Headers' section."

      val actual = deserializeSingle(linesToIterator(missingBlankLineTestData).iterator)

      actual.left.value shouldBe expected
    }

    "fail when frame building fails" in {
      val deserializer = getDeserializer(validTestFrame, buildError = true)
      val expected     = "BUILD ERROR!"

      val actual = deserializeSingle(linesToIterator(frameAsLines()).iterator, deserializer)

      actual.left.value shouldBe expected
    }

  }

  "The StompDeserializer used with a multi-frame Iterator should" - {

    "deserialize a single StompFrame" in {
      val actual = deserializeStream(linesToIterator(frameAsLines()).iterator)
      actual.head.value shouldBe validTestFrame
    }

    "deserialize multiple StompFrames" in {
      val count    = 3
      val frames   = Vector.fill(count)(validTestFrame)
      val iterator = frames.flatMap(f => linesToIterator(frameAsLines(f))).iterator
      val expected = frames.map(Right(_))

      val actual = deserializeStream(iterator).toVector

      actual shouldBe expected
    }

    "include errors in the deserialized stream" in {
      val frames   = Vector(validTestFrame, TestFrame(command = "UNKNOWN"), validTestFrame)
      val iterator = frames.flatMap(f => linesToIterator(frameAsLines(f))).iterator
      val expected =
        Vector(
          Right(validTestFrame),
          Left("The command 'UNKNOWN' is not a valid or supported STOMP command."),
          Right(validTestFrame),
        )

      val actual = deserializeStream(iterator).toVector

      actual shouldBe expected
    }

  }

  "The StompDeserializer used with a multi-frame FS2 Stream should" - {

    "deserialize a single StompFrame" in {
      val actual = deserializeFS2(linesToFS2Stream(frameAsLines()))
      actual.head.value shouldBe validTestFrame
    }

    "deserialize multiple StompFrames" in {
      val count    = 3
      val frames   = Vector.fill(count)(validTestFrame)
      val stream   = fs2.Stream.emits(frames.flatMap(f => linesToIterator(frameAsLines(f))))
      val expected = frames.map(Right(_))

      val actual = deserializeFS2(stream)

      actual shouldBe expected
    }

    "include errors in the deserialized stream" in {
      val frames = Vector(validTestFrame, TestFrame(command = "UNKNOWN"), validTestFrame)
      val stream = fs2.Stream.emits(frames.flatMap(f => linesToIterator(frameAsLines(f))))
      val expected =
        Vector(
          Right(validTestFrame),
          Left("The command 'UNKNOWN' is not a valid or supported STOMP command."),
          Right(validTestFrame),
        )

      val actual = deserializeFS2(stream)

      actual shouldBe expected
    }

  }

  private def getDeserializer(
    value: TestFrame = validTestFrame,
    buildError: Boolean = false,
    headersError: Boolean = false,
  ): StompDeserializer[TestFrame] =
    new StompDeserializer[TestFrame] {
      override protected val command: String =
        value.command

      override protected def validateHeaders(headers: Map[String, String]): Either[String, Unit] =
        Either.cond(!headersError, (), "HEADER ERROR!")

      override def buildFrame(headers: Map[String, String], body: Option[String]): Either[String, TestFrame] =
        Either.cond(!buildError, TestFrame(value.command, headers, body), "BUILD ERROR!")
    }

  private def deserializeSingle(data: Iterator[Byte], deserializer: StompDeserializer[TestFrame] = getDeserializer()) =
    StompDeserializer
      .deserialize(data, Some(deserializer))
      .map(_.asInstanceOf[TestFrame])

  private def deserializeStream(data: Iterator[Byte], deserializer: StompDeserializer[TestFrame] = getDeserializer()) =
    StompDeserializer
      .deserializeStream(data, Some(deserializer))
      .map(_.asInstanceOf[StompValue[TestFrame]])

  private def deserializeFS2(data: fs2.Stream[fs2.Pure, Byte], d: StompDeserializer[TestFrame] = getDeserializer()) =
    data
      .through(StompDeserializer.deserializeStream(Some(d)))
      .map(_.map(_.asInstanceOf[TestFrame]))
      .compile
      .toList

  private def frameAsLines(value: TestFrame = validTestFrame): Vector[String] =
    Vector(value.command) ++
    value.headers.map(x => s"${x._1}:${x._2}").toList ++
    Vector("") ++
    value.body.toVector ++
    Vector.empty

  private def linesToIterator(lines: Seq[String]): LazyList[Byte] =
    StompFrameConverters
      .linesToStream(lines)
      .appended(StompFrame.Null.toByte)

  private def linesToFS2Stream(lines: Seq[String]): fs2.Stream[fs2.Pure, Byte] =
    fs2.Stream.emits(linesToIterator(lines))

}
