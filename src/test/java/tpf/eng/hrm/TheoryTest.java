package tpf.eng.hrm;

import org.junit.jupiter.api.Test;

import eng.Chord;
import eng.KeySignature;
import eng.TriadFormat;
import tpf.eng.tri.ChromaticAscii;
import tpf.eng.tri.ChromaticFormat;

class TheoryTest {
  @Test
  void test() {
    final KeySignature keySignature = KeySignature.G;
    TriadFormat myChordFormat = new ChromaticFormat(keySignature, new ChromaticAscii());
    for (Chord chord : Theory.getChromaticTheory(keySignature)) {
      System.out.println(myChordFormat.format(chord.triad) + "\t" + chord);
    }
  }
}
