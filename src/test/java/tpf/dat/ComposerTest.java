// code by jph
package tpf.dat;

import org.junit.jupiter.api.Test;

import tpf.cfg.TpfLocal;

class ComposerTest {
  @Test
  void testSimple() {
    for (Composer composer : TpfLocal.INSTANCE.composers.allValues()) {
      System.out.println(composer);
    }
  }
}
