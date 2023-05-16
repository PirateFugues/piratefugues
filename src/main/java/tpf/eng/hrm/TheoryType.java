// code by jph
package tpf.eng.hrm;

import eng.KeyMode;
import tpf.eng.sca.KeySignature;

public enum TheoryType {
  uniform, //
  adapted, //
  ;

  // ---
  public Theory getTheory(KeySignature myKeySignature, KeyMode myKeyMode) {
    switch (this) {
    case adapted:
      return Theory.getChromaticTheory(myKeySignature);
    default:
    }
    return Theory.uniform;
  }
}
