// code by jph
package tpf.syn.sel;

import eng.ScoreArray;
import tpf.syn.Tower;

interface TowerSelector {
  /** @param myTower
   * @return index to {@link ScoreArray} in list of myTower */
  int getFavorite(Tower tower);
}
