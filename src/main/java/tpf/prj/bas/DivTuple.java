// code by jph
package tpf.prj.bas;

import sys.mat.OrderedTuple;

class DivTuple extends OrderedTuple {
  DivTuple(int division, int voice) {
    super(division, voice);
  }

  @SuppressWarnings("unchecked")
  @Override
  protected DivTuple create(int division, int voice) {
    return new DivTuple(division, voice);
  }

  public int getDivision() {
    return x;
  }

  public int getVoice() {
    return y;
  }
}
