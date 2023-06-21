// code by jph
package tpf.dat;

import org.junit.jupiter.api.Test;

class ComposerTest {
  @Test
  void testSimple() {
    for (Composer composer : Composers.allValues()) {
      System.out.println(composer);
    }
  }
}
