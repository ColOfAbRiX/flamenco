package com.colofabrix.scala.stomp.converters

import com.colofabrix.scala.stomp.types.HeartBeat
import org.scalatest.EitherValues
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers

class HeartBeatTypeConvertersSpec extends AnyFreeSpecLike with Matchers with EitherValues {

  "The heart-beat header parser for CONNECTED frames should" - {

    "convert a valid line into a Connected.HeartBeat" in {
      val line     = "12,34"
      val expected = HeartBeat(12, 34)

      val actual = HeartBeatTypeConverters.heartbeatFromString(line)

      actual.value shouldBe expected
    }

    "fail when the separator is missing" in {
      val line     = "heart-beat12,34"
      val expected = s"The string '$line' to convert is not a valid 'heart-beat' header."

      val actual = HeartBeatTypeConverters.heartbeatFromString(line)

      actual.left.value shouldBe expected
    }

    "fail when the heart-beat comma is missing" in {
      val line     = "1234"
      val expected = s"The string '$line' to convert is not a valid 'heart-beat' header."

      val actual = HeartBeatTypeConverters.heartbeatFromString(line)

      actual.left.value shouldBe expected
    }

    "fail when the outgoing heart-beat is missing" in {
      val line     = ",34"
      val expected = s"The string '$line' to convert is not a valid 'heart-beat' header."

      val actual = HeartBeatTypeConverters.heartbeatFromString(line)

      actual.left.value shouldBe expected
    }

    "fail when the incoming heart-beat is missing" in {
      val line     = "12,"
      val expected = s"The string '$line' to convert is not a valid 'heart-beat' header."

      val actual = HeartBeatTypeConverters.heartbeatFromString(line)

      actual.left.value shouldBe expected
    }

    "fail when the outgoing heart-beat is invalid" in {
      val line     = "ABC,34"
      val expected = s"The string '$line' to convert is not a valid 'heart-beat' header."

      val actual = HeartBeatTypeConverters.heartbeatFromString(line)

      actual.left.value shouldBe expected
    }

    "fail when the incoming heart-beat is invalid" in {
      val line     = "12,ABC"
      val expected = s"The string '$line' to convert is not a valid 'heart-beat' header."

      val actual = HeartBeatTypeConverters.heartbeatFromString(line)

      actual.left.value shouldBe expected
    }

  }

}
