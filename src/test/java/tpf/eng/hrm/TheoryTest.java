// code by jph
package tpf.eng.hrm;

import org.junit.jupiter.api.Test;

import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.hrm.Theory;
import ch.alpine.sonata.tri.Chord;
import ch.alpine.sonata.tri.ChromaticAscii;
import ch.alpine.sonata.tri.ChromaticFormat;
import ch.alpine.sonata.tri.TriadFormat;

class TheoryTest {
  @Test
  void test() {
    final KeySignature keySignature = KeySignature.G;
    TriadFormat triadFormat = new ChromaticFormat(keySignature, new ChromaticAscii());
    for (Chord chord : Theory.getChromaticTheory(keySignature)) {
      System.out.println(triadFormat.format(chord.triad()) + "\t" + chord);
    }
  }
}
