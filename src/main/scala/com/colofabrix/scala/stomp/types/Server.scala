package com.colofabrix.scala.stomp.types

/**
 * Used to provide information about the Server.
 */
final case class Server(name: String, version: Option[String], comment: Option[String])
