// code by jph
package tpf.enc;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.alpine.sonata.enc.Encoding;

class EncodingTest {
  @ParameterizedTest
  @EnumSource
  void testLower(Encoding encoding) {
    assertTrue(encoding.extensions().stream().allMatch(s -> s.equals(s.toLowerCase())));
  }
}
