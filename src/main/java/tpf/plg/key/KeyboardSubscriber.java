// code by jph
package tpf.plg.key;

import java.util.List;

import tpf.eng.mus.Relation;
import tpf.eng.sub.Subscriber;

public interface KeyboardSubscriber extends Subscriber {
  void pitchPressed(List<Relation> list);

  void pitchLifted(int pitch, int duration_ms);

  void backwards();
}
