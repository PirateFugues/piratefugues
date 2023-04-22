// code by jph
package tpf.eng.sub;

import tpf.dat.Tag;

public interface SaveSubscriber extends Subscriber {
  void save(Tag tag);
}
