package com.omg.network;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation used to mark a class as a handler component.
 * <p>
 * Classes annotated with {@code HandlerComponent} indicate that they are
 * eligible to be registered or scanned by a framework for handling specific
 * operations or functionalities.
 * </p>
 *
 * <p>
 * Example usage:
 *
 * <pre>
 * @HandlerComponent
 * public class MyHandler
 * {
 *   // Class implementation
 * }
 * </pre>
 * </p>
 *
 * @Retention(RetentionPolicy.RUNTIME) Specifies that this annotation should be
 *                                     retained by the JVM and accessible at
 *                                     runtime via reflection.
 *
 * @Target(ElementType.TYPE) Restricts this annotation to be applied only to
 *                           classes or interfaces.
 *
 * @version 1.0.0
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface HandlerComponent
{
}
