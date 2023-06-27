// code by jph
package tpf.utl;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import eng.Division;
import eng.Note;
import eng.ScoreArray;
import eng.Voice;
import eng.util.TpfStatics;
import sys.mat.IntRange;
import tpf.dep.Score;
import tpf.eng.mus.ScoreArrays;
import tpf.eng.mus.VoiceBuffer;

public enum Duplicates {
  ;
  public static boolean hasEmptyVoice(Score myScore) {
    return myScore.voices.stream().filter(myVoice -> myVoice.navigableMap.isEmpty()).findAny().isPresent();
  }

  public static void removeEmptyVoices(Score myScore) {
    myScore.voices = myScore.voices.stream().filter(myVoice -> !myVoice.navigableMap.isEmpty()).collect(Collectors.toList());
  }

  /** computes how much each voice is contained in any other voice
   * 
   * @param myScore
   * @return */
  public static double[][] redundant(Score myScore) {
    ScoreArray myScoreArray = ScoreArrays.create(myScore);
    int voices = myScoreArray.voices();
    double[][] myDouble = new double[voices][voices];
    int[] myInt = new int[voices];
    Set<Integer> myNavigableSet = myScoreArray.getHits();
    for (int c0 : IntRange.positive(voices)) {
      for (int c1 : myNavigableSet)
        if (myScoreArray.getPitch(c0, c1) != null)
          ++myInt[c0];
      // ---
      for (int v0 : IntRange.positive(voices))
        if (c0 != v0 && 0 < myInt[c0]) {
          for (int c1 : myNavigableSet)
            if (myScoreArray.getPitch(c0, c1) != null && myScoreArray.getPitch(v0, c1) != null
                && TpfStatics.mod12(myScoreArray.getPitch(c0, c1).pitch() - myScoreArray.getPitch(v0, c1).pitch()) == 0)
              ++myDouble[c0][v0];
          myDouble[c0][v0] /= myInt[c0];
        }
    }
    return myDouble;
  }

  public static void remove(final Score myScore) {
    double[][] myDouble = redundant(myScore);
    List<Integer> myList = new LinkedList<>();
    int voices = myScore.voices();
    for (int c0 = voices - 1; 0 <= c0; --c0) {
      boolean drop = false;
      for (int c1 : IntRange.positive(voices))
        if (!myList.contains(c1))
          drop |= Math.abs(myDouble[c0][c1] - 1) < 1e-4;
      if (drop)
        myList.add(c0);
    }
    if (!myList.isEmpty()) {
      for (int index : myList)
        myScore.voices.remove(index);
      Collections.reverse(myList);
      myScore.process.append("/drop=" + Division.toPlainString(myList));
      System.out.println("here");
    }
  }

  public static int removeDuplicateNotes(Score myScore, final int voice) {
    return removeDuplicateNotes(myScore, voice, IntRange.positive(myScore.ticks()));
  }

  public static int removeDuplicateNotes(Score myScore, final int voice, IntRange myIntRange) {
    List<Map<Integer, Note>> myList = new LinkedList<>();
    for (int count : IntRange.positive(myScore.voices()))
      if (count != voice)
        myList.add(myIntRange.capMap(myScore.voices.get(count).getNoteMapAbsolute()));
    VoiceBuffer myVoiceBuffer = new VoiceBuffer();
    Voice myVoice = myScore.voices.get(voice);
    int count = 0;
    for (Entry<Integer, Note> myEntry : myVoice.getNoteMapAbsolute().entrySet()) {
      int ticks = myEntry.getKey();
      Note note = myEntry.getValue();
      boolean myBoolean = false;
      for (Map<Integer, Note> myMap : myList)
        myBoolean |= myMap.containsKey(ticks) && myMap.get(ticks).equals(note);
      if (!myBoolean)
        myVoiceBuffer.put(note, false, ticks);
      else
        ++count;
    }
    myVoice.navigableMap.clear();
    if (!myVoiceBuffer.isEmpty())
      // helps to preserve press/motif
      myVoice.navigableMap.putAll(myVoiceBuffer.getVoice().navigableMap);
    return count;
  }
}
