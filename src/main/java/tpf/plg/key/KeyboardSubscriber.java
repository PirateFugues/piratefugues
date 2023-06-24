// code by jph
package tpf.plg.key;

import java.util.List;

import eng.Relation;

public interface KeyboardSubscriber {
  void pitchPressed(List<Relation> list);

  void pitchLifted(int pitch, int duration_ms);

  void backwards();
}
