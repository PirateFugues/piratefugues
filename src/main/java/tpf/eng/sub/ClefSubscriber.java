// code by jph
package tpf.eng.sub;

import eng.Clef;

public interface ClefSubscriber extends Subscriber {
  void clefChanged(Clef clef);
}
