// code by jph
package tpf.eng.sub;

import tpf.prj.cmp.Rating;

public interface SelectorSubscriber {
  void weightsChanged();

  void humanSet(Rating rating, double myDouble);
}
