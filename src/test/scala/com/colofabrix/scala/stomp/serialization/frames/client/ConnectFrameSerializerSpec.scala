package com.colofabrix.scala.stomp.serialization.frames

import com.colofabrix.scala.stomp.frames.client.ConnectFrame
import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.serialization.frames.client.given
import com.colofabrix.scala.stomp.serialization.StompSerializer
import com.colofabrix.scala.stomp.types.FrameHeaders
import com.colofabrix.scala.stomp.types.HeartBeat
import com.colofabrix.scala.stomp.utils.StompMatcher
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers

class ConnectFrameSerializerSpec extends AnyFreeSpecLike with Matchers with StompMatcher {

  val serializer = StompSerializer[ConnectFrame]

  "The CONNECT frame serializer should" - {

    "serialize a valid frame with all headers" in {
      val fullFrame =
        ConnectFrame(
          Seq("1.0", "1.1", "1.2"),
          "localhost",
          Some("fabrizio"),
          Some("my-passcode"),
          Some(HeartBeat(12, 34)),
          FrameHeaders.empty,
        )

      val expected =
        Vector(
          "CONNECT",
          "accept-version:1.0,1.1,1.2",
          "content-length:0",
          "heart-beat:12,34",
          "host:localhost",
          "login:fabrizio",
          "passcode:my-passcode",
          "",
          "",
        )

      val actual = serializer.serialize(fullFrame)

      actual should haveTheSameLinesAs(expected)
    }

    "serialize a valid frame that contains only the required headers" in {
      val fullFrame =
        ConnectFrame(
          Seq("1.0", "1.1", "1.2"),
          "localhost",
          None,
          None,
          None,
          FrameHeaders.empty,
        )

      val expected =
        Vector(
          "CONNECT",
          "accept-version:1.0,1.1,1.2",
          "content-length:0",
          "host:localhost",
          "",
          "",
        )

      val actual = serializer.serialize(fullFrame)

      actual should haveTheSameLinesAs(expected)
    }

  }

}
