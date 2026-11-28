package com.colofabrix.scala.stomp.types

opaque type FrameHeaders = Map[String, String]

object FrameHeaders {
  def fromMap(value: Map[String, String]): FrameHeaders =
    value

  val empty: FrameHeaders =
    Map.empty

  extension (self: FrameHeaders)
    def asMap: Map[String, String] =
      self

  extension (self: Map[String, String])
    def asFrameHeaders: FrameHeaders =
      self
}
