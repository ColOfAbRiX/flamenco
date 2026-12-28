package com.colofabrix.scala.stomp.utils

import com.colofabrix.scala.stomp.frames.StompFrame
import org.scalatest.matchers.*
import org.scalatest.TestSuite
import com.colofabrix.scala.stomp.converters.StompFrameConverters

/**
 * Scalatest matcher to compare frames.
 *
 * This is useful because it's difficult to compare raw frames, which are Iterable, and this trait gives a better visual
 * representation to spot the differences.
 */
transparent trait StompMatcher {
  import StompMatcher.*

  class StompFrameMatcher(expected: StompFrame) extends Matcher[StompFrame] {
    def apply(actual: StompFrame): MatchResult =
      if actual == expected then
        MatchResult(true, "", "The two frames are identical")
      else
        val errorMessage =
          s"""|The two STOMP frames are different!
              |Here is a visual comparison of the two frames case classes:
              |
              |ACTUAL:   ${actual.toString}
              |EXPECTED: ${expected.toString}
              |""".stripMargin

        MatchResult(false, errorMessage, "The two frames are identical")
  }

  class ByteArrayMatcher(expected: Iterable[Byte]) extends Matcher[Iterable[Byte]] {
    def apply(actual: Iterable[Byte]): MatchResult =
      if actual.toVector == expected.toVector then
        MatchResult(true, "", "The two frames are identical")
      else
        val prettyExpected = asHexDumpLines(expected)
        val prettyActual   = asHexDumpLines(actual)
        val compared =
          (prettyExpected.zipAll(prettyActual, "", ""))
            .flatMap {
              case (expected, actual) =>
                Vector(s"EXP: $expected", s"ACT: $actual", "")
            }
            .mkString("\n")

        val errorMessage =
          s"""|The two STOMP frames are different!
              |Here is a visual comparison of the two frames, byte by byte:
              |
              |     POSITION                    HEX VALUES                           ASCII
              |$compared
              |""".stripMargin

        MatchResult(false, errorMessage, "The two frames are identical")
  }

  /**
   * Compares the actual StompFrame with the expected StompFrame.
   */
  def beTheSameFrameAs(expected: StompFrame): StompFrameMatcher =
    new StompFrameMatcher(expected)

  /**
   * Compares the actual Iterable[Byte] with the expected Iterable[Byte] byte by byte.
   */
  def haveTheSameBytesAs(expected: Iterable[Byte]): ByteArrayMatcher =
    new ByteArrayMatcher(expected)

  /**
   * Compares the actual Iterable[Byte] with the expected Seq[String] interpreted as a sequential representation of the
   * frame as lines (which means the lines are used to build a frame).
   */
  def haveTheSameLinesAs(expected: Seq[String]): ByteArrayMatcher =
    new ByteArrayMatcher(linesToBytes(expected))
}

private[stomp] object StompMatcher extends StompMatcher {

  def linesToBytes(lines: Seq[String]): Iterable[Byte] =
    lines
      .mkString(StompFrame.EOL.toString)
      .getBytes(StompFrame.Charset)
      .appended(0.toByte)

  def asHexDumpLines(lines: Seq[String]): Vector[String] =
    asHexDumpLines(linesToBytes(lines))

  // From https://github.com/ccamel/stomp-client/blob/master/src/main/scala/me/ccm/stomp/util/ByteUtils.scala
  def asHexDumpLines(bs: Iterable[Byte]): Vector[String] =
    val size     = 0x10
    val bufBytes = new Array[Option[Byte]](size)
    val bufChars = new Array[Option[Char]](size)
    val builder  = new StringBuilder

    for (b, offset) <- bs.zipWithIndex do
      val p = offset % size

      bufBytes(p) = Some(b)
      bufChars(p) = Some(if b >= 32 && b < 127 then b.toChar else '.')

      if (p == size - 1) || (offset + 1 == bs.size) then
        val start = (offset / size) * size

        for i <- p + 1 until size do
          bufBytes(i) = None
          bufChars(i) = None

        val hexBytes =
          bufBytes.map {
            case Some(v) => "%02x".format(v.toInt & 0xff)
            case None    => "  "
          }

        builder
          .append(f"$start%08x")
          .append("  ")
          .append(hexBytes.mkString(" "))
          .append("  ")
          .append(bufChars.flatten.mkString("|", "", "|"))
          .append("\n")

    builder
      .toString
      .split("\n")
      .toVector

}
