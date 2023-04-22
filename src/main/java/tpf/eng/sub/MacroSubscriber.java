// code by jph
package tpf.eng.sub;

import sys.mat.IntRange;

public interface MacroSubscriber extends Subscriber {
  void fireChange(IntRange intRange);
}
