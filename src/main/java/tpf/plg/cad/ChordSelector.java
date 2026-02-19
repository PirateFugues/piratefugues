// code by jph
package tpf.plg.cad;

import java.util.LinkedList;
import java.util.List;

import ch.alpine.sonata.tri.Triad;

class ChordSelector {
  List<Triad> list = new LinkedList<>(); // sheaf format
  private int myIndex = 0;

  void toggleSelected(Triad triad, List<Triad> myBackup) {
    int index = list.indexOf(triad);
    if (0 <= index)
      myIndex = index;
    else //
    if (myBackup != null) {
      setSelection(myBackup);
      toggleSelected(triad, null);
    }
  }

  Triad getSelectedTriad() {
    return list.get(myIndex);
  }

  void incrementSelection(int delta) {
    myIndex = Math.floorMod(myIndex + delta, list.size());
  }

  void setSelection(List<Triad> list) {
    if (list.isEmpty())
      throw new RuntimeException("arg!");
    Triad triad = this.list.isEmpty() ? null : getSelectedTriad();
    this.list = list;
    myIndex = Math.max(0, list.indexOf(triad));
  }

  boolean selectedIndexMatches(int index) {
    return myIndex == index;
  }
}
