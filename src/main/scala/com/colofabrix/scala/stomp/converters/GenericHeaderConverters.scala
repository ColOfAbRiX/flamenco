package com.colofabrix.scala.stomp.converters

import com.colofabrix.scala.stomp.StompValue
import scala.util.matching.Regex

/**
 * Adapters for generic headers
 */
private[stomp] object GenericHeaderConverters {

  def headerFromString(value: String): StompValue[(String, String)] =
    genericHeaderRegex
      .findFirstMatchIn(value)
      .map { m =>
        Right((m.group("key"), m.group("value")))
      }
      .getOrElse(Left("The string value to convert is not a valid 'server' header."))

  def headerToString(value: (String, String)): String =
    s"${value._1.toLowerCase}:${value._2}"

  private val genericHeaderRegex: Regex =
    "([^:]+):(.+)$"
      .r("key", "value")

}
