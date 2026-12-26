package dev.cjber.classicstructures;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GroundHeightTest {
  @Test
  void flatGroundAndEvenSlopesKeepTheColumnHeight() {
    assertEquals(64, GroundHeight.around(100, -40, (x, z) -> 64));
    assertEquals(64 + 100 - 40, GroundHeight.around(100, -40, (x, z) -> 64 + x + z));
  }

  @Test
  void narrowOpeningTakesTheGroundAroundIt() {
    assertEquals(66, GroundHeight.around(-955, 172, (x, z) -> x >= -957 && x <= -955 ? 56 : 66));
    assertEquals(66, GroundHeight.around(172, -955, (x, z) -> z >= -957 && z <= -955 ? 56 : 66));
  }
}
