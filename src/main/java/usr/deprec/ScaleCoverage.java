// code by jph
package usr.deprec;

import java.io.Serializable;
import java.util.Collections;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;

import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.Scale;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.Tone;
import ch.alpine.sonata.hrm.ScaleEmitter;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.utl.ScoreOps;
import tpf.dat.Musedatas;
import tpf.dat.TagIO;
import tpf.eng.mod.AmbienceScaleEmitter;

@Deprecated
class ScaleCoverage implements Serializable {
  public final ScaleEmitter myScaleEmitter;
  public final NavigableMap<Integer, Integer> myNavigableMap = new TreeMap<>(); // beg -> end

  public ScaleCoverage(ScaleEmitter myScaleEmitter) {
    this.myScaleEmitter = myScaleEmitter;
  }

  public void updateMap(Score myScore) {
    myNavigableMap.clear();
    for (Entry<ScoreEntry, Note> myEntry : ScoreOps.getNoteEntries(myScore).entrySet()) {
      int ticks = myEntry.getKey().ticks();
      Tone myTone = myEntry.getValue().tone();
      Set<Tone> mySet = Collections.singleton(myTone);
      Integer myInteger = myScaleEmitter.digest(ticks, mySet);
      if (myInteger != null)
        put(myInteger, ticks);
    }
    Integer myInteger = myScaleEmitter.finish();
    if (myInteger != null)
      put(myInteger, myScore.ticks());
  }

  private void put(int beg, int end) {
    if (end <= beg)
      throw new RuntimeException("chord coverage has invalid entry: " + beg + " => " + end);
    myNavigableMap.put(beg, end);
  }

  public Entry<Integer, Integer> coveringEntry(int ticks) {
    Entry<Integer, Integer> myEntry = myNavigableMap.lowerEntry(ticks + 1);
    return myEntry != null && ticks < myEntry.getValue() ? myEntry : null;
  }

  public Scale getScale() {
    return myScaleEmitter.getScale();
  }

  public static void main(String[] args) {
    Musedatas.of("Bach_WellTemperedClavier1").getTagStream().forEach(tag -> {
      Score score = TagIO.read(tag);
      System.out.println(score.keySignature + " --- " + tag);
      for (KeySignature keySignature : KeySignature.values()) {
        ScaleCoverage myScaleCoverage = new ScaleCoverage(new AmbienceScaleEmitter(keySignature.diatonicScale()));
        myScaleCoverage.updateMap(score);
        if (!myScaleCoverage.myNavigableMap.isEmpty())
          System.out.println(keySignature + " " + myScaleCoverage.myNavigableMap);
      }
    });
  }
}
