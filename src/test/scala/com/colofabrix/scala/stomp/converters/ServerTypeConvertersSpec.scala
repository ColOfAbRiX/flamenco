package com.colofabrix.scala.stomp.converters

import com.colofabrix.scala.stomp.types.Server
import org.scalatest.EitherValues
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers

class ServerTypeConvertersSpec extends AnyFreeSpecLike with Matchers with EitherValues {

  "The server header parser for CONNECTED frames should" - {

    "convert a server name" in {
      val line     = "localhost"
      val expected = Server("localhost", None, None)

      val actual = ServerTypeConverters.serverFromString(line)

      actual.value shouldBe expected
    }

    "convert a server name and version" in {
      val line     = "localhost/1.2"
      val expected = Server("localhost", Some("1.2"), None)

      val actual = ServerTypeConverters.serverFromString(line)

      actual.value shouldBe expected
    }

    "convert a server name, version and comment" in {
      val line     = "localhost/1.2 my local testing server"
      val expected = Server("localhost", Some("1.2"), Some("my local testing server"))

      val actual = ServerTypeConverters.serverFromString(line)

      actual.value shouldBe expected
    }

  }

}
