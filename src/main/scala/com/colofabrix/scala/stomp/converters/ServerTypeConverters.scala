package com.colofabrix.scala.stomp.converters

import cats.implicits.catsSyntaxEitherId
import com.colofabrix.scala.stomp.*
import com.colofabrix.scala.stomp.types.Server
import scala.util.matching.Regex

/**
 * Converters for the Server type
 */
private[stomp] object ServerTypeConverters {

  private val serverHeaderRegex: Regex =
    "^([^/]+)(?:/([^\\s]+)(?: (.+))?)?$"
      .r("name", "version", "comment")

  def serverFromString(value: String): StompValue[Server] =
    serverHeaderRegex
      .findFirstMatchIn(value)
      .map { m =>
        val name    = m.group("name")
        val version = Option(m.group("version"))
        val comment = Option(m.group("comment"))
        Server(name, version, comment).asRight[String]
      }
      .getOrElse(s"The string '$value' to convert is not a valid 'server' header.".asLeft)

}
