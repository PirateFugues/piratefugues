// code by jph
package tpf.syn.bld;

import java.util.NavigableSet;

import tpf.eng.sub.Subscriber;

public interface InlayBuilderSubscriber extends Subscriber {
  /** @param changed
   * @param navigableSet
   * @param myTicks not null if found */
  void searchStatus(boolean changed, NavigableSet<Integer> navigableSet, Integer myTicks);

  void detectedAt(int ticks, int voice);

  void stateChanged(boolean searching);
}
