// code by jph
package tpf.eng;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.ext.Serialization;
import eng.Tone;

class ToneTest {
  @Test
  void testEquals() throws ClassNotFoundException, IOException {
    for (int ivory = -49; ivory <= 49; ++ivory)
      assertEquals(Tone.from(ivory, 0), Serialization.copy(Tone.from(ivory, 0)));
  }
}
