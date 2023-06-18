// code by jph
package tpf.syn.ten;

import java.util.HashMap;
import java.util.Map;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.sca.Ceiling;
import ch.alpine.tensor.sca.Floor;
import sys.mat.IntRange;

public class TensionBridge {
  final IntRange ticksRange;
  final Map<Integer, String> map = new HashMap<>();

  public TensionBridge(Scalar beg, Scalar end) {
    ticksRange = new IntRange(Floor.intValueExact(beg), Ceiling.intValueExact(end));
  }
}
