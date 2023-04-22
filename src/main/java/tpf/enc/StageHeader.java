// code by jph
package tpf.enc;

import java.util.HashSet;
import java.util.Set;

import sys.dat.UniqueValue;
import sys.mat.Fraction;
import tpf.eng.sca.KeySignature;

class StageHeader {
  String comment;
  /** type of {@link KeySignature} */
  Set<Integer> type = new HashSet<>();
  UniqueValue<Integer> quarter = new UniqueValue<>();
  UniqueValue<String> meter = new UniqueValue<>();

  int getMeasure() {
    return Fraction.parseFraction(meter.get()).times(4 * quarter.get()).toInteger();
  }

  /** only assigned by {@link Stage1Reader} */
  int measure_st1;

  boolean isConsistent_st1() {
    return getMeasure() == measure_st1;
  }
}
