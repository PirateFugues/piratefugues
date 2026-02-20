// code by jph
package tpf.cfg;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class GlobalPtrTest {
  @Test
  void test() {
    GlobalPtr globalPtr = new GlobalPtr();
    assertFalse(globalPtr.isValid());
  }
}
