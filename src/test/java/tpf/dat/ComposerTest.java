// code by jph
package tpf.dat;

import org.junit.jupiter.api.Test;

class ComposerTest {
  @Test
  void testSimple() {
    for (Composer composer : Composer.values()) {
      System.out.println(composer);
    }
  }
}
