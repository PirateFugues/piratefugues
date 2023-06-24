// code by jph
package tpf.eng.hrm;

import eng.KeyMode;
import eng.KeySignature;

public enum TheoryType {
  uniform,
  adapted;

  // ---
  public Theory getTheory(KeySignature keySignature, KeyMode keyMode) {
    switch (this) {
    case adapted:
      return Theory.getChromaticTheory(keySignature);
    default:
    }
    return Theory.uniform;
  }
}
