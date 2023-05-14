// code by jph
package tpf.eng.tri;

import tpf.eng.KeyMode;
import tpf.eng.sca.KeySignature;

public enum TriadText {
  HARMONIC, //
  CHROMATIC, //
  ;

  // ---
  public TriadFormat getTriadFormat(KeySignature keySignature, KeyMode keyMode) {
    switch (this) {
    case HARMONIC:
      return new SheafFormat(keySignature, keyMode);
    case CHROMATIC:
      return new ChromaticFormat(keySignature, new ChromaticUnicode());
    }
    return null;
  }
}
