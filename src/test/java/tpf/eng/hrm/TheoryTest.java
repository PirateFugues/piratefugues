package tpf.eng.hrm;

import org.junit.jupiter.api.Test;

import eng.KeySignature;
import eng.hrm.Theory;
import eng.tri.Chord;
import eng.tri.ChromaticAscii;
import eng.tri.ChromaticFormat;
import eng.tri.TriadFormat;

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
