// code by jph
package tpf.prj.cmp;

import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;

import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import tpf.syn.Tower;

/** helps to detect onset of material from the repertoire */
class TraceSet {
  final Trace myTrace;

  // final Set<Integer> mySet; // FIX
  public TraceSet(Torrent torrent) {
    myTrace = new Trace(torrent.list.subList(0, 4));
    // mySet = myTorrent.myAttributes.mySortedSet;
  }
}

/** count coverage by repertoire.
 * each tick counts, not just hits */
@Deprecated
class LibraryRating extends AbstractRating { // FIXME TPF this class is in a state of total mess
  static final int maxmeasures = 8;
  // ---
  /** excerpt of score relevant to tower starting from a measure boundary */
  // private ScoreArray myScoreArrayLight;
  /** number of ticks from begin of myScoreArrayLight to position of end of tower */
  // private int light_ticks;
  // private int right_ticks;
  /** list of voices captures only part around the tower */
  private final List<Voice> myVoices = new LinkedList<>();
  // private final List<TraceSet> myList = new LinkedList<>();

  // ??? can demand than if any solution > 0, filter tower and pick from filtered tower, or magic const for effectively excluding a scoreArray from becoming a
  // solution
  LibraryRating(Tower tower) {
    super(tower);
    int min = tower.ticks_offset;
    int max = tower.ticks_offset + tower.getTotalTicks() + 1;
    for (Voice myVoice : myScore.voices) {
      Voice myPart = new Voice();
      myPart.clef = myVoice.clef;
      myVoices.add(myPart);
      // one torrent that starts strictly before tower (for trace building) ...
      Integer myInteger = myVoice.navigableMap.lowerKey(tower.ticks_offset);
      // ... until any torrent that does not start outside of tower
      myPart.navigableMap.putAll(myVoice.navigableMap.subMap( //
          myInteger == null ? 0 : myInteger, //
          tower.ticks_offset + tower.getTotalTicks() + 1));
      // ---
      myInteger = myPart.navigableMap.lowerKey(min);
      if (myInteger != null)
        min = myInteger;
      // ---
      Entry<Integer, Torrent> myEntry = myPart.getEntryOver(max);
      if (myEntry != null)
        max = myEntry.getKey() + myEntry.getValue().ticks();
    }
    int past = tower.ticks_offset - maxmeasures * myScore.measure();
    if (min < past) {
      // don't allow min to go too far into the past
      System.out.println("dropping history from " + min + " to " + past);
      min = Math.max(min, past);
    }
    min = myScore.division.floorToMeasure(min);
    // myScoreArrayLight = ScoreArray.create(myVoices, max).extract(min, max);
    // light_ticks = myTower.ticks_offset - min;
    // right_ticks = light_ticks + myTower.getTotalTicks();
    // ---
    // FIX reintroduce
    // for (Torrent myTorrent : myScore.myRepertoire.myList)
    // if (3 < myTorrent.myList.size())
    // myList.add(new TraceSet(myTorrent));
  }

  @Override
  int evaluate(EvaluationPack myEvaluationPack) {
    // ScoreArray myScoreArray = myEvaluationPack.myScoreArray;
    // return 0;
    // if (myScore.myMaterials.isEmpty())
    // return 0;
    // ---
    // myScoreArrayLight.overwrite(light_ticks, myScoreArray);
    // myScoreArrayLight.updateVoices(myScore.myKeySignature, myVoices);
    // // FIX reintroduce
    // // Factorization.factor(myScore.myRepertoire, myVoices, myScore.measure()); // exits fast if repertoire is empty
    // // ---
    // if (light_ticks + myScoreArray.ticks != right_ticks)
    // throw new RuntimeException("score array length not consistent!? " + myScoreArray.ticks);
    // // ---
    // int value = 0; // Factorization.coverage(myVoices, light_ticks, right_ticks);
    // int voice = 0;
    // for (Voice myVoice : myVoices) {
    // for (Entry<Integer, Torrent> myEntry : myVoice) {
    // Torrent myTorrent = myEntry.getValue();
    // if (myTorrent.myAttributes.isAppended()) { // not already material
    // int current = myTorrent.ticks(); // Math.min(right_ticks - myEntry.getKey(), myTorrent.ticks());
    // // FIX reintroduce
    // // int original = myScore.myRepertoire.myList.get(myTorrent.myAttributes.getIndex()).ticks();
    // int original = 0;
    // int reward = Math.min(current, original); // original < current ? 0 : current; //
    // // System.out.println("reward for existing = " + reward);
    // value += reward;
    // }
    // }
    // // get torrent that reaches at least until the end of tower, also might go beyond
    // Entry<Integer, Torrent> myEntry = myVoice.getEntryOver(right_ticks - 1);
    // if (myEntry != null) {
    // Torrent myTorrent = myEntry.getValue();
    // if (!myTorrent.myAttributes.isAppended()) { // not already material
    // // heuristic: any chance to extend further? (no 100% guarantee for completion)
    // if (myScoreArrayLight.myBoolean[voice][right_ticks] == null) {
    // int start = myEntry.getKey();
    // if (right_ticks - start != myTorrent.ticks())
    // throw new RuntimeException("something is wrong by construction!");
    // int size = myTorrent.myList.size();
    // int max = 0;
    // for (int c0 = 2; c0 < 4; ++c0)
    // if (c0 <= size) {
    // List<Note> myNotes = myTorrent.myList.subList(size - c0, size);
    // int ticks = 0;
    // for (Note myNote : myNotes)
    // ticks += myNote.ticks;
    // int modus = myScore.myDivision.modMeasure(right_ticks - ticks);
    // for (TraceSet myTraceSet : myList)
    // if (myTraceSet.mySet.contains(modus)) {
    // int overlap = myTraceSet.myTrace.overlap(myNotes);
    // // if (0 < overlap)
    // // System.out.println(modus + " overlap=" + overlap + " notes: " + myNotes);
    // max = Math.max(max, overlap);
    // }
    // }
    // value += max;
    // }
    // }
    // }
    // ++voice;
    // }
    // return value;
    return 0;
  }
}
