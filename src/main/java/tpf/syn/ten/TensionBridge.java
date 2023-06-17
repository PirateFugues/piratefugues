// code by jph
package tpf.syn.ten;

import java.util.HashMap;
import java.util.Map;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.sca.Ceiling;
import ch.alpine.tensor.sca.Floor;
import tpf.gui.TicksRange;

public class TensionBridge {
  final TicksRange ticksRange;
  final Map<Integer, String> map = new HashMap<>();

  public TensionBridge(Scalar beg, Scalar end) {
    ticksRange = new TicksRange(Floor.intValueExact(beg), Ceiling.intValueExact(end));
  }
}
