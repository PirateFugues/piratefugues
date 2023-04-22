// code by jph
package usr.deprec;

import java.io.Serializable;
import java.util.Collections;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;

import tpf.dat.Musedata;
import tpf.dat.ScoreIO;
import tpf.eng.Note;
import tpf.eng.Tone;
import tpf.eng.hrm.AmbienceScaleEmitter;
import tpf.eng.hrm.ScaleEmitter;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreEntry;
import tpf.eng.mus.ScoreOps;
import tpf.eng.sca.KeySignature;
import tpf.eng.sca.Scale;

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
      Tone myTone = myEntry.getValue().getTone();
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
    Musedata.of("Bach_WellTemperedClavier1").getTagStream().forEach(myTag -> {
      Score myScore = ScoreIO.read(myTag);
      System.out.println(myScore.keySignature + " --- " + myTag);
      for (KeySignature myKeySignature : KeySignature.values()) {
        ScaleCoverage myScaleCoverage = new ScaleCoverage(new AmbienceScaleEmitter(myKeySignature.diatonicScale()));
        myScaleCoverage.updateMap(myScore);
        if (!myScaleCoverage.myNavigableMap.isEmpty())
          System.out.println(myKeySignature + " " + myScaleCoverage.myNavigableMap);
      }
    });
  }
}
