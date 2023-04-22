// code by jph
package tpf.eng.mod;

import java.util.Collection;

import sys.mat.IntegerMath;

class SwingHelper {
  final int mod;
  final int range;

  SwingHelper(int mod, int range) {
    this.mod = mod;
    this.range = range;
  }

  boolean allClear(Collection<Integer> myCollection) {
    return IntegerMath.gcd(myCollection) % mod == 0;
  }

  int getRyhtmDelta(int ticks) {
    if (ticks % mod != 0)
      throw new RuntimeException();
    ticks %= range;
    return ticks == 0 ? 0 : (range - ticks);
  }
}
