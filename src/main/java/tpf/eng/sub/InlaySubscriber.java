// code by jph
package tpf.eng.sub;

import tpf.syn.Inlay;

public interface InlaySubscriber extends Subscriber {
  void inlayInstalled(Inlay inlay);

  void inlayRemoved();
}
