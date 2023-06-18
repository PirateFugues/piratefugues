// code by jph
package tpf.eng.sub;

import tpf.dep.Score;

public interface MetaSubscriber extends Subscriber {
  void changed(Score score);
}
