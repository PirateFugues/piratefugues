// code by jph
package tpf.eng.mod;

import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.TreeMap;

import ch.alpine.sonata.tri.Triad;
import tpf.eng.sub.SubscriberList;
import tpf.eng.sub.TowerSubscriber;
import tpf.syn.Tower;

public class TowerModel {
  final ScoreModel myScoreModel;
  /** the tower map is empty or contains one tower, so a single reference would be sufficient.
   * however the iteration feature of the map is better than checking for null. */
  public final NavigableMap<Integer, Tower> myTowerMap = new TreeMap<>();
  public final SubscriberList<TowerSubscriber> towerSubscribers = new SubscriberList<>();

  public TowerModel(ScoreModel myScoreModel) {
    this.myScoreModel = myScoreModel;
  }

  public void install(Tower myTower) {
    // installation of tower prevents snapshot update
    myTowerMap.put(myTower.ticks_offset, myTower);
    myScoreModel.installScoreArray(myTower.ticks_offset, myTower.getSelectedArray());
    // ---
    towerSubscribers.forEach(myTowerSubscriber -> myTowerSubscriber.installedTower(myTower));
  }

  public void deinstall(Tower myTower) {
    myTowerMap.remove(myTower.ticks_offset);
    if (!myScoreModel.canEditTorrents())
      throw new RuntimeException("model should be editable");
    myScoreModel.installScoreArray(myTower.ticks_offset, myTower.scoreArrayCopy);
    // ---
    deinstalledTower();
  }

  public void deinstalledTower() {
    towerSubscribers.forEach(TowerSubscriber::deinstalledTower);
  }

  /** function only clears the tower from the model
   * use install and deinstall functions
   * 
   * @param myTower */
  public void finalizeTower(Tower myTower) {
    myTowerMap.remove(myTower.ticks_offset);
    if (!myScoreModel.canEditTorrents())
      throw new RuntimeException("model should be editable");
    deinstalledTower(); // call was added rather late
    // TODO TPF why is this necessary:
    myScoreModel.fireChange(myTower.ticks_offset, myTower.ticks_offset + myTower.getTotalTicks());
  }

  public Tower getTowerOver(int mouse_ticks) {
    Entry<Integer, Tower> myEntry = myTowerMap.lowerEntry(mouse_ticks + 1);
    if (myEntry != null) {
      Tower myTower = myEntry.getValue();
      if (mouse_ticks < myTower.ticks_offset + myTower.getTotalTicks())
        return myTower;
    }
    return null;
  }

  public void setCadenceFilter(List<Triad> myList) {
    if (!myTowerMap.isEmpty()) {
      myTowerMap.firstEntry().getValue().setCadenceFilter(myList);
    }
  }
  // public boolean isEmpty() {
  // return myTowerMap.isEmpty();
  // }
}
