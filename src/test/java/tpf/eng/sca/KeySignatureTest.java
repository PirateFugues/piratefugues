// code by jph
package tpf.eng.sca;

import junit.framework.TestCase;

public class KeySignatureTest extends TestCase {
  public void testPositiveType() {
    assertEquals(KeySignature.fromType(0), KeySignature.C);
    assertEquals(KeySignature.fromType(1), KeySignature.G);
    assertEquals(KeySignature.fromType(2), KeySignature.D);
  }

  public void testNegativeType() {
    assertEquals(KeySignature.fromType(-1), KeySignature.F);
    assertEquals(KeySignature.fromType(-2), KeySignature.Bb);
  }

  public void testTonic() {
    assertEquals(KeySignature.fromTonic(-1), KeySignature.B);
    assertEquals(KeySignature.fromTonic(0), KeySignature.C);
    assertEquals(KeySignature.fromTonic(1), KeySignature.Db);
    assertEquals(KeySignature.fromTonic(2), KeySignature.D);
  }

  public void testTonics() {
    for (int tonic = -6; tonic < 6; ++tonic) {
      KeySignature keySignature = KeySignature.fromTonic(tonic);
      assertEquals(keySignature.tonic(), tonic);
    }
  }
}
