// code by jph
package tpf.eng.mus;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import ch.alpine.sonata.Pitch;
import ch.alpine.tensor.ext.Serialization;

class PitchTest {
  @Test
  void testSimple() throws ClassNotFoundException, IOException {
    Pitch pitch1 = Pitch.from(7, true);
    Pitch pitch2 = Serialization.copy(Pitch.from(7, true));
    assertEquals(pitch1, pitch2);
  }
}
