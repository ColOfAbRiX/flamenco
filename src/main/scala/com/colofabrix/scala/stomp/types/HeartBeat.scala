package com.colofabrix.scala.stomp.types

/**
 * Used to test the healthiness of the underlying TCP connection.
 *
 * @param outgoingHeartBeats Represents what the sender of the frame can do
 * @param incomingHeartBeats Represents what the sender of the frame would like to get
 */
final case class HeartBeat(outgoingHeartBeats: Int, incomingHeartBeats: Int)
