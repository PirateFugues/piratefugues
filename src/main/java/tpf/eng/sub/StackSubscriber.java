// code by jph
package tpf.eng.sub;

import java.util.Stack;

import tpf.syn.Tower;
import tpf.syn.bld.TowerEvent;

public interface StackSubscriber extends Subscriber {
  void beforeEmit();

  void towerProgress(TowerEvent myTowerEvent);

  void stackChanged(Stack<Tower> myStack);
}
