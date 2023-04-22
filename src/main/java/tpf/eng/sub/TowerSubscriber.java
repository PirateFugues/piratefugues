// code by jph
package tpf.eng.sub;

import tpf.syn.Tower;

/** when tower is intalled (includes tower selection changes) */
public interface TowerSubscriber extends Subscriber {
  void installedTower(Tower myTower);

  void deinstalledTower();
}
