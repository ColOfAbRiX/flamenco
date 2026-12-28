package com.colofabrix.scala.stomp.converters

import com.colofabrix.scala.stomp.frames.StompFrame
import scala.collection.immutable.Queue

/**
 * Utility functions for conversion of data
 */
private[stomp] object StompFrameConverters {

  def linesToQueue(lines: Seq[String]): Queue[Byte] =
    Queue.from {
      lines
        .mkString(StompFrame.EOL.toString)
        .getBytes(StompFrame.Charset)
    }

  def linesToStream(lines: Seq[String]): LazyList[Byte] =
    LazyList.from {
      lines
        .mkString(StompFrame.EOL.toString)
        .getBytes(StompFrame.Charset)
    }

  def bytesToString(bytes: Iterable[Byte]): String =
    new String(bytes.toArray, StompFrame.Charset)

}
