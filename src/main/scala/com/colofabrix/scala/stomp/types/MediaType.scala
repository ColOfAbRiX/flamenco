package com.colofabrix.scala.stomp.types

import com.colofabrix.scala.stomp.*
import scala.util.matching.Regex

opaque type MediaType = String

/**
 * Representation of a MIME type
 */
object MediaType {

  def apply(value: String): StompValue[MediaType] =
    if mimeTypeRegex.matches(value) then
      Right(value)
    else
      Left(s"The string '$value' is not a valid MIME type")

  def fromValueUnsafe(value: String): MediaType =
    value

  // TODO: Add proper Media Type regex: https://www.wikiwand.com/en/Media_type
  private val mimeTypeRegex: Regex =
    "(\\w+|\\*)/([\\w\\-+.]+|\\*)(;\\s*\\w+\\s*=\\s*(\\S+))?".r

}
