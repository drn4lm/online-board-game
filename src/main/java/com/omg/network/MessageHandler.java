package com.omg.network;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark methods as message handlers for specific message types.
 * <p>
 * This annotation can be applied to methods, enabling them to be dynamically
 * registered as handlers based on the provided message type. The handler
 * methods must have the appropriate signature to process incoming messages.
 * </p>
 *
 * <p>
 * Example usage:
 *
 * <pre>
 * &#64;MessageHandler("messageTypeExample")
 * public void handleMessage(Message message)
 * {
 *   // Handle the message here.
 * }
 * </pre>
 * </p>
 *
 * @Retention(RetentionPolicy.RUNTIME) Indicates that the annotation should be
 *                                     retained by the JVM so it can be accessed
 *                                     during runtime through reflection.
 *
 * @Target(ElementType.METHOD) Specifies that this annotation can only be
 *                             applied to method declarations.
 *
 * @version 1.0.0
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface MessageHandler
{
  /**
   * Specifies the message type that this handler processes.
   *
   * @return A {@code String} representing the message type.
   */
  String value();
}
