// code by jph
package tpf.eng.sub;

import tpf.eng.mus.Clef;

public interface ClefSubscriber extends Subscriber {
  void clefChanged(Clef clef);
}
