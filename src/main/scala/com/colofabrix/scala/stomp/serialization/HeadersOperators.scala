package com.colofabrix.scala.stomp.serialization

import com.colofabrix.scala.stomp.StompValue
import com.colofabrix.scala.stomp.converters.GenericHeaderConverters.unescapeHeaderValue
import cats.implicits.{ catsSyntaxEitherId, toTraverseOps }

object HeadersOperators {

  def setRequiredHeader[A](name: String, value: A): Option[(String, String)] =
    Some(name -> value.toString)

  def setRequiredHeader[A](name: String, value: A)(f: A => String): Option[(String, String)] =
    Some(name -> f(value))

  def setOptionalHeader[A](name: String, value: Option[A]): Option[(String, String)] =
    value.map(name -> _.toString)

  def setOptionalHeader[A](name: String, value: Option[A])(f: A => String): Option[(String, String)] =
    value.map(name -> f(_))

  def getOptionalHeader[A](headers: Map[String, String], name: String): StompValue[Option[String]] =
    headers
      .get(name)
      .asRight[String]

  def getOptionalHeader[A](
    headers: Map[String, String],
    name: String,
  )(f: String => StompValue[A],
  ): StompValue[Option[A]] =
    headers
      .get(name)
      .traverse(f)

  def getRequiredHeader(headers: Map[String, String], name: String): StompValue[String] =
    headers
      .get(name)
      .fold(s"Missing required header '$name'".asLeft[String])(_.asRight[String])

  def getUserHeaders(headers: Map[String, String], existing: Set[String]): StompValue[Map[String, String]] =
    (headers -- existing).asRight

  def getUnescapedHeaders(headers: Map[String, String]): StompValue[Map[String, String]] =
    headers
      .toVector
      .traverse { case (name, value) =>
        unescapeHeaderValue(value).map(name -> _)
      }
      .map(_.toMap)

}
