package com.colofabrix.scala.stomp.converters

import cats.implicits.{ catsSyntaxEitherId }
import com.colofabrix.scala.stomp.StompValue
import scala.annotation.tailrec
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
    s"${value._1}:${value._2}"

  def escapeHeaderValue(value: String): String =
    value
      .flatMap {
        case '\\'  => "\\\\"
        case '\r'  => "\\r"
        case '\n'  => "\\n"
        case ':'   => "\\c"
        case other => other.toString
      }

  def unescapeHeaderValue(value: String): StompValue[String] =
    unescapeCharacters(value.toList, "", pendingEscape = false)

  @tailrec
  private def unescapeCharacters(
    remaining: List[Char],
    accumulated: String,
    pendingEscape: Boolean,
  ): StompValue[String] =
    remaining match {
      case Nil =>
        if pendingEscape then "Undefined escape sequence at the end of the header value".asLeft
        else accumulated.asRight

      case character :: rest =>
        if pendingEscape then
          character match {
            case 'r'   => unescapeCharacters(rest, accumulated + '\r', pendingEscape = false)
            case 'n'   => unescapeCharacters(rest, accumulated + '\n', pendingEscape = false)
            case 'c'   => unescapeCharacters(rest, accumulated + ':', pendingEscape = false)
            case '\\'  => unescapeCharacters(rest, accumulated + '\\', pendingEscape = false)
            case other => s"Undefined escape sequence '\\$other' in header value".asLeft
          }
        else if character == '\\' then
          unescapeCharacters(rest, accumulated, pendingEscape = true)
        else
          unescapeCharacters(rest, accumulated + character, pendingEscape = false)
    }

  private val genericHeaderRegex: Regex =
    "([^:]+):(.*)$"
      .r("key", "value")

}
