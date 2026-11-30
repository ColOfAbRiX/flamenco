package com.colofabrix.scala.stomp.serialization.frames.server

import com.colofabrix.scala.stomp.*
import com.colofabrix.scala.stomp.frames.server.ReceiptFrame
import com.colofabrix.scala.stomp.serialization.HeadersOperators.*
import com.colofabrix.scala.stomp.serialization.StompDeserializer
import com.colofabrix.scala.stomp.types.FrameHeaders.*

given receiptFrameSerializer: StompDeserializer[ReceiptFrame] with {
  import ReceiptFrame.*

  override protected val command: String =
    "RECEIPT"

  override protected def validateHeaders(headers: Map[String, String]): StompValue[Unit] =
    val missing = requiredHeaders -- headers.keySet
    Either.cond(missing.isEmpty, (), s"Missing one or more required headers: ${missing.mkString(",")}")

  override protected def buildFrame(headers: Map[String, String], body: Option[String]): StompValue[ReceiptFrame] =
    for
      receiptId   <- getRequiredHeader(headers, "receipt-id")
      userDefined <- getUserHeaders(headers, requiredHeaders + "content-length")
    yield
      ReceiptFrame(receiptId, userDefined.asFrameHeaders)
}
