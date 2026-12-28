package com.colofabrix.scala.stomp.serialization

import com.colofabrix.scala.stomp.converters.GenericHeaderConverters
import com.colofabrix.scala.stomp.converters.GenericHeaderConverters.escapeHeaderValue
import com.colofabrix.scala.stomp.converters.StompFrameConverters.*
import com.colofabrix.scala.stomp.frames.StompFrame
import scala.collection.immutable.Queue

/**
 * Typeclass to serialize STOMP frames
 */
private[stomp] trait StompSerializer[-A <: StompFrame]:

  /** String name of the STOMP command */
  protected val command: String

  /** Whether the header values must be escaped, false only for CONNECT and CONNECTED frames */
  protected def escapeHeaders: Boolean = true

  /** Map containing the required headers */
  protected def headers(frame: A): Map[String, String]

  /** Body of the frame, if present */
  protected def body(frame: A): Option[String]

  /**
   * Serializes a STOMP frame into a sequence of bytes
   */
  final def serialize(frame: A): Queue[Byte] =
    StompSerializer.serialize(command, headers(frame), body(frame), escapeHeaders)

/**
 * Serializer of STOMP frames
 */
object StompSerializer:

  /**
   * Creates a new STOMP frame serializer for a specific StompFrame type
   */
  def apply[A <: StompFrame](using serializer: StompSerializer[A]) =
    serializer

  /**
   * Global serializer for STOMP frames to wire encoded data
   */
  def serialize(command: String, headers: Map[String, String], body: Option[String]): Queue[Byte] =
    serialize(command, headers, body, escapeHeaders = true)

  /**
   * Global serializer for STOMP frames to wire encoded data, with control over the header escaping
   */
  def serialize(
    command: String,
    headers: Map[String, String],
    body: Option[String],
    escapeHeaders: Boolean,
  ): Queue[Byte] =
    val commandBytes = linesToQueue(command.toUpperCase :: Nil)

    val bodyBytes = linesToQueue(body.toSeq)

    val contentLength =
      body
        .map(_ => bodyBytes.length)
        .getOrElse(0)
        .toString

    val cleanedHeaders =
      headers
        .filterNot(_._1 == "content-length")
        .updated("content-length", contentLength)
        .map(headerToWire(escapeHeaders))
        .toSeq
        .sorted // This is to make testing predictable

    val headerBytes = linesToQueue(cleanedHeaders)

    commandBytes :+
    StompFrame.EOL.toByte :++
    headerBytes :+
    StompFrame.EOL.toByte :+
    StompFrame.EOL.toByte :++
    bodyBytes :+
    0.toByte

  private def headerToWire(escape: Boolean)(value: (String, String)): String =
    if escape then
      val escaped =
        (
          escapeHeaderValue(value._1),
          escapeHeaderValue(value._2),
        )
      GenericHeaderConverters.headerToString(escaped)
    else
      GenericHeaderConverters.headerToString(value)
