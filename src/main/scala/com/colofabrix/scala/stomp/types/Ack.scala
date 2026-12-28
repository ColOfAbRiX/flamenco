package com.colofabrix.scala.stomp.types

/**
 * Message acknowledgment mode.
 */
enum Ack(value: String):

  /**
   *  The client does not need to send the server ACK frames for the messages it receives. The server will assume the
   *  client has received the message as soon as it sends it to the client.
   */
  case Auto extends Ack("auto")

  /**
   * The client MUST send the server ACK frames for the messages it processes. The ACK frames sent by the client will be
   * treated as a cumulative acknowledgment. This means the acknowledgment operates on the message specified in the ACK
   * frame and all messages sent to the subscription before the ACK'ed message.
   */
  case Client extends Ack("client")

  /**
   * The acknowledgment operates just like the client acknowledgment mode except that the ACK or NACK frames sent by the
   * client are not cumulative. This means that an ACK or NACK frame for a subsequent message MUST NOT cause a previous
   * message to get acknowledged.
   */
  case ClientIndividual extends Ack("client-individual")
