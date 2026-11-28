package com.colofabrix.scala.stomp.converters

import org.scalatest.EitherValues
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers

class GenericHeaderConvertersSpec extends AnyFreeSpecLike with Matchers with EitherValues {

  "The generic header parser should" - {

    "discover key and value of the header" in {
      val line     = "my-key:my-value"
      val expected = ("my-key", "my-value")

      val actual = GenericHeaderConverters.headerFromString(line)

      actual.value shouldBe expected
    }

    "fail when the key is missing" in {
      val line     = ":my-value"
      val expected = "The string value to convert is not a valid 'server' header."

      val actual = GenericHeaderConverters.headerFromString(line)

      actual.left.value shouldBe expected
    }

    "fail when the value is missing" in {
      val line     = "my-key:"
      val expected = "The string value to convert is not a valid 'server' header."

      val actual = GenericHeaderConverters.headerFromString(line)

      actual.left.value shouldBe expected
    }

    "fail when the separator is missing" in {
      val line     = "my-keymy-value"
      val expected = "The string value to convert is not a valid 'server' header."

      val actual = GenericHeaderConverters.headerFromString(line)

      actual.left.value shouldBe expected
    }

  }

}
