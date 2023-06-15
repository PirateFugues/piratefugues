// code by jph
package tpf.gui;

import sys.mat.IntRange;

// TODO TPF consider to use IntRange/Clip instead
@Deprecated
public class TicksRange extends IntRange {
  @SuppressWarnings("unchecked")
  @Override
  protected TicksRange create(int min, int max) {
    return new TicksRange(min, max);
  }

  public TicksRange(int min, int max) {
    super(min, max);
  }
}
