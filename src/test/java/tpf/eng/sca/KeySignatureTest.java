// code by jph
package tpf.eng.sca;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import eng.KeySignature;

class KeySignatureTest {
  @Test
  void testPositiveType() {
    assertEquals(KeySignature.fromType(0), KeySignature.C);
    assertEquals(KeySignature.fromType(1), KeySignature.G);
    assertEquals(KeySignature.fromType(2), KeySignature.D);
  }

  @Test
  void testNegativeType() {
    assertEquals(KeySignature.fromType(-1), KeySignature.F);
    assertEquals(KeySignature.fromType(-2), KeySignature.Bb);
  }

  @Test
  void testTonic() {
    assertEquals(KeySignature.fromTonic(-1), KeySignature.B);
    assertEquals(KeySignature.fromTonic(0), KeySignature.C);
    assertEquals(KeySignature.fromTonic(1), KeySignature.Db);
    assertEquals(KeySignature.fromTonic(2), KeySignature.D);
  }

  @Test
  void testTonics() {
    for (int tonic = -6; tonic < 6; ++tonic) {
      KeySignature keySignature = KeySignature.fromTonic(tonic);
      assertEquals(keySignature.tonic(), tonic);
    }
  }
}
