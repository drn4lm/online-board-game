package com.omg.network;

/**
 * Enum representing the modes of transmitting messages.
 * <p>
 * Provides two transmission modes that define how messages are handled in terms
 * of reliability and acknowledgment.
 *
 * @version 1.0.0
 */
public enum TransmitMode
{
  /**
   * Messages are sent reliably to the target.
   * <p>
   * If necessary, messages are resent multiple times until the target
   * acknowledges receipt.
   */
  RELIABLE,

  /**
   * Messages are sent at most once and may not reach the target.
   * <p>
   * If the message gets lost, it is not resent. Additionally, if no receiver is
   * available, the message is dropped without being sent.
   */
  UNREALIABLE;
}
