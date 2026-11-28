package com.colofabrix.scala.stomp.converters

import cats.implicits.catsSyntaxEitherId
import com.colofabrix.scala.stomp.*
import com.colofabrix.scala.stomp.types.HeartBeat
import scala.util.matching.Regex

/**
 * Converters for the HeartBeat type
 */
private[stomp] object HeartBeatTypeConverters {

  private val heartbeatHeaderRegex: Regex =
    "^(\\d+),(\\d+)$"
      .r("outgoing", "incoming")

  def heartbeatFromString(value: String): StompValue[HeartBeat] =
    heartbeatHeaderRegex
      .findFirstMatchIn(value)
      .map { m =>
        val outgoing = m.group("outgoing").toInt
        val incoming = m.group("incoming").toInt
        HeartBeat(outgoing, incoming).asRight
      }
      .getOrElse(s"The string '$value' to convert is not a valid 'heart-beat' header.".asLeft)

}
