// code by jph
package usr.ana;

import tpf.eng.Chord;
import tpf.eng.hrm.Theory;
import tpf.eng.sca.KeySignature;
import tpf.eng.tri.ChromaticAscii;
import tpf.eng.tri.ChromaticFormat;
import tpf.eng.tri.TriadFormat;

public class TheoryTest {
  public static void main(String[] args) {
    final KeySignature myKeySignature = KeySignature.G;
    TriadFormat myChordFormat = new ChromaticFormat(myKeySignature, new ChromaticAscii());
    for (Chord myChord : Theory.getChromaticTheory(myKeySignature)) {
      System.out.println(myChordFormat.format(myChord.triad) + "\t" + myChord);
    }
  }
}
