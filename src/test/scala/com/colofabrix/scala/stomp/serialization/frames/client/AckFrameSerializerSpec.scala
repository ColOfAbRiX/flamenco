package com.colofabrix.scala.stomp.serialization.frames

import com.colofabrix.scala.stomp.frames.client.AckFrame
import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.serialization.frames.client.given
import com.colofabrix.scala.stomp.serialization.StompSerializer
import com.colofabrix.scala.stomp.types.FrameHeaders
import com.colofabrix.scala.stomp.utils.StompMatcher
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers

class AckFrameSerializerSpec extends AnyFreeSpecLike with Matchers with StompMatcher {

  val serializer = StompSerializer[AckFrame]

  "The ACK frame serializer should" - {

    "serialize a valid frame with all headers" in {
      val fullFrame = AckFrame("123", Some("first"), FrameHeaders.empty)

      val expected =
        Vector(
          "ACK",
          "content-length:0",
          "id:123",
          "transaction:first",
          "",
          "",
        )

      val actual = serializer.serialize(fullFrame)

      actual should haveTheSameLinesAs(expected)
    }

    "serialize a valid frame that contains only the required headers" in {
      val fullFrame = AckFrame("123", None, FrameHeaders.empty)

      val expected =
        Vector(
          "ACK",
          "content-length:0",
          "id:123",
          "",
          "",
        )

      val actual = serializer.serialize(fullFrame)

      actual should haveTheSameLinesAs(expected)
    }

  }

}
