// code by jph
package tpf.syn.ten;

import java.util.HashMap;
import java.util.Map;

import sys.mat.Fraction;
import tpf.gui.TicksRange;

public class TensionBridge {
  final TicksRange ticksRange;
  final Map<Integer, String> map = new HashMap<>();

  public TensionBridge(Fraction beg, Fraction end) {
    ticksRange = new TicksRange(beg.floor(), end.ceiling());
  }
}
