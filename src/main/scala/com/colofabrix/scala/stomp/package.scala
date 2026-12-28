package com.colofabrix.scala.stomp

type StompValue[+A] = Either[String, A]
val StompValue: Either.type = Either
