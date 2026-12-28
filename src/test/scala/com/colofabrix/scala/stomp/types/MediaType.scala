package com.colofabrix.scala.stomp.types

import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers
import com.colofabrix.scala.stomp.types.MediaType
import org.scalatest.EitherValues

class MediaTypeSpec extends AnyFreeSpecLike with Matchers with EitherValues {

  "MediaType" - {

    "should convert all sample media types" in {
      for sample <- samples do
        val actual = MediaType.apply(sample)
        actual.value shouldBe a[MediaType]
    }

    lazy val samples: Seq[String] =
      Vector(
        "image/jpeg",
        "application/atom+xml",
        "application/EDI-X12",
        "application/xml-dtd",
        "application/zip",
        "application/vnd.openxmlformats-officedocument.presentationml.presentation",
        "video/quicktime",
        "application/json; indent=4",
        "application/json",
        "text/*",
        "*/*",
      )

  }

}
