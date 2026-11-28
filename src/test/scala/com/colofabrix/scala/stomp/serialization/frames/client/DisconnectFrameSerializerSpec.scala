package com.colofabrix.scala.stomp.serialization.frames

import com.colofabrix.scala.stomp.frames.client.DisconnectFrame
import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.serialization.frames.client.given
import com.colofabrix.scala.stomp.serialization.StompSerializer
import com.colofabrix.scala.stomp.types.FrameHeaders
import com.colofabrix.scala.stomp.utils.StompMatcher
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers

class DisconnectFrameSerializerSpec extends AnyFreeSpecLike with Matchers with StompMatcher {

  val serializer = StompSerializer[DisconnectFrame]

  "The DISCONNECT frame serializer should" - {

    "serialize a valid frame with all headers" in {
      val fullFrame = DisconnectFrame(Some("123"), FrameHeaders.empty)

      val expected =
        Vector(
          "DISCONNECT",
          "content-length:0",
          "receipt:123",
          "",
          "",
        )

      val actual = serializer.serialize(fullFrame)

      actual should haveTheSameLinesAs(expected)
    }

    "serialize a valid frame that contains onl the required headers" in {
      val fullFrame = DisconnectFrame(None, FrameHeaders.empty)

      val expected =
        Vector(
          "DISCONNECT",
          "content-length:0",
          "",
          "",
        )

      val actual = serializer.serialize(fullFrame)

      actual should haveTheSameLinesAs(expected)
    }

  }

}
