package com.colofabrix.scala.stomp.serialization.frames

import com.colofabrix.scala.stomp.frames.client.SendFrame
import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.serialization.frames.client.given
import com.colofabrix.scala.stomp.serialization.StompSerializer
import com.colofabrix.scala.stomp.types.FrameHeaders
import com.colofabrix.scala.stomp.types.MediaType
import com.colofabrix.scala.stomp.utils.StompMatcher
import org.scalatest.EitherValues
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers

class SendFrameSerializerSpec extends AnyFreeSpecLike with Matchers with StompMatcher with EitherValues {

  val serializer = StompSerializer[SendFrame]

  "The SEND frame serializer should" - {

    "serialize a valid frame with all headers" in {
      val fullFrame =
        SendFrame(
          "123",
          Some(MediaType("text/plain").value),
          Some("transaction-id"),
          FrameHeaders.empty,
          Some("the-body"),
        )

      val expected =
        Vector(
          "SEND",
          s"content-length:${fullFrame.body.get.length}",
          "content-type:text/plain",
          "destination:123",
          "transaction:transaction-id",
          "",
          "the-body",
        )

      val actual = serializer.serialize(fullFrame)

      actual should haveTheSameLinesAs(expected)
    }

    "serialize a valid frame that contains only the required headers and no body" in {
      val fullFrame =
        SendFrame(
          "123",
          None,
          None,
          FrameHeaders.empty,
          None,
        )

      val expected =
        Vector(
          "SEND",
          "content-length:0",
          "destination:123",
          "",
          "",
        )

      val actual = serializer.serialize(fullFrame)

      actual should haveTheSameLinesAs(expected)
    }

  }

}
