package com.colofabrix.scala.stomp.frames

import com.colofabrix.scala.stomp.types.FrameHeaders
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets

/**
 * A STOMP frame.
 *
 * The client and server will communicate using STOMP frames sent over the stream. A frame's structure looks like:
 *
 * COMMAND header1:value1 header2:value2
 *
 * Body^@
 *
 * The frame starts with a command string terminated by an end-of-line (EOL). Following the command are zero or more
 * header entries in <key>:<value> format. Each header entry is terminated by an EOL. A blank line (i.e. an extra EOL)
 * indicates the end of the headers and the beginning of the body. The body is then followed by the NULL octet
 * (represented by in this doc by ^@).
 */
trait StompFrame

object StompFrame {
  val Charset: Charset = StandardCharsets.UTF_8
  val EOL: Char        = 0x0a
  val Null: Char       = '\u0000'
}
