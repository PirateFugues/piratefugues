// code by jph
package tpf.eng.sub;

import tpf.eng.mus.Score;

public interface MetaSubscriber extends Subscriber {
  void changed(Score score);
}
