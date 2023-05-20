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
    final KeySignature myKeySignature = KeySignature.G;
    TriadFormat myChordFormat = new ChromaticFormat(myKeySignature, new ChromaticAscii());
    for (Chord myChord : Theory.getChromaticTheory(myKeySignature)) {
      System.out.println(myChordFormat.format(myChord.triad) + "\t" + myChord);
    }
  }
}
