package dev.cjber.classicstructures;

import java.util.Arrays;
import java.util.function.IntBinaryOperator;

public final class GroundHeight {
  /** About a house front, so an opening too narrow to hold a house never sets the height. */
  private static final int SPACING = 8;

  private GroundHeight() {}

  /**
   * The median height of a 3 by 3 grid around a column: the column's own height on flat ground and
   * even slopes, and the height of the ground around it when it falls in a narrow opening.
   */
  public static int around(int x, int z, IntBinaryOperator height) {
    int[] heights = new int[9];
    int index = 0;
    for (int dx = -SPACING; dx <= SPACING; dx += SPACING) {
      for (int dz = -SPACING; dz <= SPACING; dz += SPACING) {
        heights[index++] = height.applyAsInt(x + dx, z + dz);
      }
    }
    Arrays.sort(heights);
    return heights[4];
  }
}
