// code by jph
package tpf.utl.lin;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import ch.alpine.tensor.ext.Lists;

public class Bridge {
  final int ticks; // not essential, as Bridge is stored in a naviMap
  /** contains indices to voices
   * 2 <= size() */
  public final List<Integer> list = new LinkedList<>(); // voices
  public final int ivory; // ivory of first note
  private int best_voice = -1;
  private boolean inSingleVoice = false;
  /** possibly reassigned outside, if no notes in between */
  public boolean isTrivial = false;
  public int end;

  public Bridge(int ticks, int voice, int ivory) {
    this.ticks = ticks;
    list.add(voice);
    this.ivory = ivory;
  }

  public void consolidatesAt(int end) {
    Map<Integer, Integer> map = new TreeMap<>();
    for (int voice : list)
      map.put(voice, map.containsKey(voice) ? map.get(voice) + 1 : 1);
    best_voice = list.get(0);
    int cmp = map.get(best_voice);
    for (int voice : Lists.rest(list))
      if (cmp < map.get(voice)) {
        best_voice = voice;
        cmp = map.get(best_voice);
      }
    isTrivial = inSingleVoice = map.size() == 1;
    this.end = end;
  }

  public boolean inSingleVoice() {
    return inSingleVoice;
  }

  public int getVoice() {
    return best_voice;
  }

  @Override
  public String toString() {
    return "<Bridge ticks=" + ticks + " voice=" + best_voice + " ivory=" + ivory + " trivial=" + isTrivial + " " + list + ">";
  }
}
