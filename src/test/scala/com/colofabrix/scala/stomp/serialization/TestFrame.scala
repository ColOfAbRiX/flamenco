package com.colofabrix.scala.stomp.serialization

import com.colofabrix.scala.stomp.frames.StompFrame
import java.nio.charset.StandardCharsets

final case class TestFrame(
  command: String = "TEST",
  headers: Map[String, String] = Map.empty,
  body: Option[String] = None,
) extends StompFrame {

  def bodyLength: Int =
    body
      .map(_.getBytes(StandardCharsets.UTF_8).length)
      .getOrElse(0)

}

object TestFrame {

  val validTestFrame: TestFrame =
    TestFrame(
      command = "TEST",
      headers = Map(
        "header-1"   -> "header-value-1",
        "optional-2" -> "optional-value-2",
      ),
      body = Some("\u03c4\u03b7\u03b5\u002d\u03b2\u03bf\u03b4\u03c8."), // τηε-βοδψ a.k.a. the-body
    )

}
