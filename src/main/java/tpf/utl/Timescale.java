// code by jph
package tpf.utl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.TreeMap;

import eng.Division;
import eng.Metric;
import eng.Note;
import sys.mat.MapOperations;
import tpf.eng.mus.Score;
import tpf.eng.mus.Voice;
import tpf.syn.Torrent;

public class Timescale {
  /** modification of myScore.division is not handled, but has to be managed outside function
   * 
   * @param myScore
   * @param gcd */
  static void pack(final Score myScore, int gcd) {
    for (Voice myVoice : myScore.voices)
      pack(myVoice, gcd);
    // ---
    myScore.quarter /= gcd;
    myScore.process.append("/pack=" + gcd);
    // final Fraction myFraction = new Fraction(1, gcd);
    for (Voice myVoice : myScore.voices) {
      MapOperations.scaleMapSafe(myVoice.shake, gcd);
      MapOperations.scaleMapSafe(myVoice.press, gcd);
      MapOperations.scaleMapSafe(myVoice.lyric, gcd);
      MapOperations.scaleMapSafe(myVoice.fbass, gcd);
      MapOperations.scaleMapSafe(myVoice.motif, gcd);
    }
    MapOperations.scaleMapSafe(myScore.triad, gcd);
    MapOperations.scaleMapSafe(myScore.text, gcd);
  }

  private static void pack(final Voice myVoice, final int gcd) {
    NavigableMap<Integer, Torrent> myNavigableMap = new TreeMap<>();
    for (Entry<Integer, Torrent> myEntry : myVoice)
      myNavigableMap.put(myEntry.getKey() / gcd, pack(myEntry.getValue(), gcd));
    myVoice.navigableMap = myNavigableMap;
  }

  private static Torrent pack(final Torrent myTorrent, final int gcd) {
    for (Note myNote : myTorrent)
      myNote.setTicks(myNote.getTicks() / gcd);
    return myTorrent;
  }

  public static void stretch(final Score myScore, Integer... myFactors) {
    stretch(myScore, Arrays.asList(myFactors));
  }

  /** @param myScore is final, as the changes are made to the object itself
   * @param myFactors */
  static void stretch(final Score myScore, List<Integer> myFactors) {
    for (int gcd : myFactors)
      if (1 < gcd) {
        List<Integer> myList = new ArrayList<>();
        for (int myInt : myScore.division.getList())
          myList.add(myInt * gcd);
        myList.add(1);
        myScore.division = new Division(myList);
        for (Voice myVoice : myScore.voices)
          stretchNotes(myVoice, gcd);
        myScore.quarter *= gcd;
        MapOperations.scaleMap(myScore.triad, gcd);
        MapOperations.scaleMap(myScore.text, gcd);
      }
    myScore.process.append("/stretch=" + myFactors);
  }

  public static void stretchNotes(final Voice myVoice, final int gcd) {
    NavigableMap<Integer, Torrent> myNavigableMap = new TreeMap<>();
    for (Entry<Integer, Torrent> myEntry : myVoice)
      myNavigableMap.put(myEntry.getKey() * gcd, stretch(myEntry.getValue(), gcd));
    myVoice.navigableMap = myNavigableMap;
    MapOperations.scaleMap(myVoice.shake, gcd);
    MapOperations.scaleMap(myVoice.press, gcd);
    MapOperations.scaleMap(myVoice.lyric, gcd);
    MapOperations.scaleMap(myVoice.fbass, gcd);
    MapOperations.scaleMap(myVoice.motif, gcd);
  }

  private static Torrent stretch(final Torrent myTorrent, final int gcd) {
    for (Note myNote : myTorrent)
      myNote.setTicks(myNote.getTicks() * gcd);
    return myTorrent;
  }

  public static boolean canStretch(Score score, int factor) {
    return Metric.measuresList.contains(score.measure() * factor) //
        && Metric.quartersList.contains(score.quarter * factor);
  }
}
