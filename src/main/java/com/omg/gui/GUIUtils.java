package com.omg.gui;

public class GUIUtils
{
  /**
   * Identical to C# MathHelper.SmoothStep() in the XNA framework. Performs a
   * cubic interpolation from a point a to b, based on the value t.
   *
   * @param a The starting point of the value.
   * @param b The end point of the value.
   * @param t The progress in which the value has gone from a to b. Must be
   *          between 0.0 - 1.0.
   * @return The value within the range [a, b], interpolated 'smoothly' by t.
   */
  public static double smoothStep(double a, double b, double t)
  {
    t = clamp(t, 0.0, 1.0); // Ensure t is within [0, 1]
    return a + (b - a) * (t * t * (3 - 2 * t));
  }

  /**
   * Identical to C# Math.clamp() in the XNA framework. Ensures a value stays
   * within the bounds of the min - max defined within the parameters.
   *
   * @param value The value that is being 'clamped.'
   * @param min   The lower bound of the value.
   * @param max   The upper bound of the value.
   * @return The updated value that now fits within the bounds of the min - max.
   */
  private static double clamp(double value, double min, double max)
  {
    return Math.max(min, Math.min(max, value));
  }
}
