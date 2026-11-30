package com.colofabrix.scala.stomp.serialization

import cats.data.StateT
import cats.implicits.{ catsSyntaxApplyOps, catsSyntaxEitherId, toTraverseOps }
import com.colofabrix.scala.stomp.*
import com.colofabrix.scala.stomp.converters.GenericHeaderConverters.*
import com.colofabrix.scala.stomp.converters.StompFrameConverters.*
import com.colofabrix.scala.stomp.serialization.HeadersOperators.getUnescapedHeaders
import com.colofabrix.scala.stomp.frames.server.*
import com.colofabrix.scala.stomp.frames.StompFrame
import com.colofabrix.scala.stomp.serialization.frames.server.given
import fs2.Pipe
import scala.annotation.tailrec
import scala.collection.immutable.Queue

/**
 * Typeclass to deserialize STOMP frames
 */
private[stomp] trait StompDeserializer[+A <: StompFrame]:

  /**
   * The name of the command handled by the StompDeserializer
   */
  protected def command: String

  /**
   * Whether the header values must be unescaped, false only for CONNECT and CONNECTED frames
   */
  protected def escapedHeaders: Boolean = true

  /**
   * Builds a Frame from the various sections of data
   */
  protected def buildFrame(headers: Map[String, String], body: Option[String]): StompValue[A]

  /**
   * Validates the headers for the frame
   */
  protected def validateHeaders(headers: Map[String, String]): StompValue[Unit]

/**
 * Deserializer of STOMP frames
 */
private[stomp] object StompDeserializer {

  private enum Section {
    case Command
    case Headers
    case BlankLine
    case Body
    case OverflownBody
    case EndOfFrame
    case Idle
  }

  private case class ParserStatus(
    body: Option[String] = None,
    buffer: Queue[Byte] = Queue.empty,
    command: Option[String] = None,
    contentLength: Int = 0,
    headers: Map[String, String] = Map.empty,
    section: Section = Section.Command,
    stringHeaders: Vector[String] = Vector.empty,
  )

  private type MaybeDeserializer = Option[StompDeserializer[StompFrame]]

  /**
   * Global deserializer for wire encoded data to STOMP frames that uses an Iterable
   */
  final def deserialize(data: Iterable[Byte]): StompValue[StompFrame] =
    deserialize(data.iterator)

  /**
   * Global deserializer for wire encoded data to STOMP frames that uses an Iterator
   */
  final def deserialize(data: Iterator[Byte]): StompValue[StompFrame] =
    deserialize(data, None)

  /**
   * Global deserializer for wire encoded data to STOMP frames that uses an Iterator and a custom deserializer
   */
  final def deserialize(data: Iterator[Byte], deserializer: MaybeDeserializer): StompValue[StompFrame] =
    for
      status <- consumeIterator(ParserStatus().asRight[String], data)
      result <- buildFromStatus(status, deserializer)
    yield result

  /**
   * Global deserializer for wire encoded data to STOMP frames that uses an Iterable
   */
  final def deserializeStream(data: Iterable[Byte]): LazyList[StompValue[StompFrame]] =
    deserializeStream(data.iterator, None)

  /**
   * Global deserializer for wire encoded data to STOMP frames that uses an Iterable
   */
  final def deserializeStream(data: Iterator[Byte]): LazyList[StompValue[StompFrame]] =
    deserializeStream(data, None)

  /**
   * Global deserializer for wire encoded data to STOMP frames that uses an Iterator and a custom deserializer
   */
  final def deserializeStream(data: Iterator[Byte], deserializer: MaybeDeserializer): LazyList[StompValue[StompFrame]] =
    deserializeStreamBuffered(data.buffered, deserializer)

  /**
   * Global deserializer for wire encoded data to STOMP frames that uses FS2 Stream
   */
  final def deserializeStream[F[_]]: Pipe[F, Byte, StompValue[StompFrame]] =
    deserializeStream(None)

  /**
   * Global deserializer for wire encoded data to STOMP frames that uses FS2 Stream and a custom deserializer
   */
  final def deserializeStream[F[_]](deserializer: MaybeDeserializer): Pipe[F, Byte, StompValue[StompFrame]] =
    data =>
      data
        .scan(ParserStatus().asRight[String]) { (status, byte) =>
          status match {
            case Right(s) => processByte(byte, s).runS(s)
            case error    => error
          }
        }
        .collect {
          case Right(s) if s.isEndOfFrame => buildFromStatus(s, deserializer)
          case Left(e)                    => e.asLeft
        }

  //  Building  //

  private def deserializeStreamBuffered(
    data: BufferedIterator[Byte],
    deserializer: MaybeDeserializer,
  ): LazyList[StompValue[StompFrame]] =
    skipFrameSeparators(data)

    if !data.hasNext then
      LazyList.empty
    else
      val head =
        for
          status <- consumeIterator(ParserStatus().asRight[String], data)
          result <- buildFromStatus(status, deserializer)
        yield result

      LazyList.cons(head, deserializeStreamBuffered(data, deserializer))

  private def skipFrameSeparators(data: BufferedIterator[Byte]): Unit =
    while (data.hasNext && isFrameSeparator(data.head)) data.next()

  private def isFrameSeparator(byte: Byte): Boolean =
    byte == StompFrame.EOL.toByte || byte == '\r'.toByte

  @tailrec
  private def consumeIterator(status: StompValue[ParserStatus], data: Iterator[Byte]): StompValue[ParserStatus] =
    status match {
      case Right(s) if !s.isEndOfFrame && data.hasNext => consumeIterator(processByte(data.next(), s).runS(s), data)
      case _                                           => status
    }

  private def buildFromStatus(status: ParserStatus, deserializerO: MaybeDeserializer): StompValue[StompFrame] =
    val command = status.command.getOrElse("")
    for
      deserializer <- deserializerO.fold(discoverDeserializer(command))(_.asRight)
      _            <- validateStatus(deserializer, status)
      headers      <- decodeHeaders(deserializer, status.headers)
      _            <- deserializer.validateHeaders(headers)
      result       <- deserializer.buildFrame(headers, status.body)
    yield result

  private def decodeHeaders(
    deserializer: StompDeserializer[?],
    headers: Map[String, String],
  ): StompValue[Map[String, String]] =
    if deserializer.escapedHeaders then getUnescapedHeaders(headers)
    else headers.asRight[String]

  private def discoverDeserializer(command: String): Either[String, StompDeserializer[StompFrame]] =
    command.toUpperCase match {
      case "CONNECTED" => summon[StompDeserializer[ConnectedFrame]].asRight
      case "ERROR"     => summon[StompDeserializer[ErrorFrame]].asRight
      case "RECEIPT"   => summon[StompDeserializer[ReceiptFrame]].asRight
      case "MESSAGE"   => "The deserializer for the MESSAGE frame is not implemented.".asLeft
      case _           => s"Type of STOMP frame '$command' not recognized.".asLeft
    }

  private def validateStatus(deserializer: StompDeserializer[?], status: ParserStatus): StompValue[Unit] =
    val command = status.command.getOrElse("")
    if command.isEmpty || command != deserializer.command then
      s"The command '${command}' is not a valid or supported STOMP command.".asLeft
    else if status.section != Section.EndOfFrame then
      s"The STOMP frame is not complete, stopped when parsing the '${status.section}' section.".asLeft
    else
      ().asRight

  //  Checkers  //

  extension (self: Byte) {
    private def isNull: Boolean = self == StompFrame.Null.toByte
    private def isEol: Boolean  = self == StompFrame.EOL.toByte
    private def isCr: Boolean   = self == '\r'.toByte
  }

  extension (self: ParserStatus) {
    private def isBufferEmpty: Boolean = self.buffer.isEmpty
    private def isAfterBody: Boolean   = self.contentLength > 0 && self.buffer.length == self.contentLength
    private def isEndOfFrame: Boolean  = self.section == Section.EndOfFrame
  }

  //  Parsing  //

  private type FrameProcessor = StateT[StompValue, ParserStatus, Unit]
  private val FrameProcessor: StateT.type = StateT

  private def processByte(byte: Byte, status: ParserStatus): FrameProcessor =
    status.section match {
      case Section.Command =>
        if byte.isCr then doNothing()
        else if byte.isEol then processBufferAsCommand() *> changeSection(Section.Headers)
        else storeByte(byte)

      case Section.Headers =>
        if byte.isCr then doNothing()
        else if byte.isEol && !status.isBufferEmpty then processBufferAsHeader()
        else if byte.isEol && status.isBufferEmpty then processHeaders() *> changeSection(Section.BlankLine)
        else if byte.isNull && status.isBufferEmpty then processHeaders() *> changeSection(Section.EndOfFrame)
        else storeByte(byte)

      case Section.BlankLine =>
        if byte.isNull then changeSection(Section.EndOfFrame)
        else storeByte(byte) *> changeSection(Section.Body)

      case Section.Body =>
        if status.contentLength == 0 && byte.isNull then processBufferAsBody() *> changeSection(Section.EndOfFrame)
        else if status.isAfterBody && byte.isNull then processBufferAsBody() *> changeSection(Section.EndOfFrame)
        else if status.isAfterBody then processBufferAsBody() *> changeSection(Section.OverflownBody)
        else storeByte(byte)

      case Section.OverflownBody =>
        if byte.isNull then changeSection(Section.EndOfFrame)
        else doNothing()

      case Section.EndOfFrame =>
        if byte.isEol || byte.isCr then resetStatus() *> changeSection(Section.Idle)
        else resetStatus() *> changeSection(Section.Command) *> storeByte(byte)

      case Section.Idle =>
        if byte.isEol || byte.isCr then doNothing()
        else changeSection(Section.Command) *> storeByte(byte)
    }

  //  Setters  //

  private def doNothing(): FrameProcessor =
    FrameProcessor.empty

  private def resetStatus(): FrameProcessor =
    FrameProcessor.modify(_ => ParserStatus())

  private def storeByte(byte: Byte): FrameProcessor =
    FrameProcessor.modify { status =>
      status.copy(buffer = status.buffer.appended(byte))
    }

  private def changeSection(section: Section): FrameProcessor =
    FrameProcessor.modify(_.copy(section = section))

  //  Section processors  //

  private def processBufferAsCommand(): FrameProcessor =
    FrameProcessor.modifyF { status =>
      val bufferAsString = bytesToString(status.buffer)
      status.copy(command = Some(bufferAsString), buffer = Queue.empty).asRight
    }

  private def processBufferAsHeader(): FrameProcessor =
    FrameProcessor.modify { status =>
      val bufferAsString = bytesToString(status.buffer)
      val updatedHeaders = status.stringHeaders :+ bufferAsString
      status.copy(stringHeaders = updatedHeaders, buffer = Queue.empty)
    }

  private def processBufferAsBody(): FrameProcessor =
    FrameProcessor.modify { status =>
      val bufferAsString = bytesToString(status.buffer)
      status.copy(body = Some(bufferAsString), buffer = Queue.empty)
    }

  private def processHeaders(): FrameProcessor =
    FrameProcessor.modifyF { status =>
      status
        .stringHeaders
        .traverse(headerFromString)
        .map { headers =>
          val mapHeaders =
            headers.foldLeft(Map.empty[String, String]) { (accumulated, header) =>
              if accumulated.contains(header._1) then accumulated
              else accumulated + header
            }

          val contentLength =
            mapHeaders
              .get("content-length")
              .flatMap(_.toIntOption)
              .filterNot(_ < 0)
              .getOrElse(0)

          status.copy(contentLength = contentLength, headers = mapHeaders)
        }
    }

}
