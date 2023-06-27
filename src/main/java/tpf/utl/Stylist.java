// code by jph
package tpf.utl;

import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import ch.alpine.tensor.RationalScalar;
import ch.alpine.tensor.sca.Ceiling;
import eng.Clef;
import eng.Voice;
import eng.scr.Score;
import sys.mat.IntRange;
import sys.mat.Ratio;

public enum Stylist {
  ;
  public static void defaultStyle(Score myScore) {
    Map<Clef, List<Integer>> myMap = new EnumMap<>(Clef.class);
    // ---
    // assign clefs
    {
      int voice = 0;
      for (Voice myVoice : myScore.voices) {
        assignBestClef(myVoice, Clef.piano_sheet);
        // the default choice applies only to non-empty voices
        // if (!defaultStyle(0, myVoice))
        // TODO TPF
        // myVoice.myClef = voice < (myScore.voices() + 1) / 2 ? Clef.TREBLE : Clef.BASS; // assignment in case voice is empty
        if (!myMap.containsKey(myVoice.clef))
          myMap.put(myVoice.clef, new LinkedList<>());
        myMap.get(myVoice.clef).add(voice);
        ++voice;
      }
    }
    // assign stems (depends on clef assignment
    for (List<Integer> myList : myMap.values()) {
      int split = Ceiling.intValueExact(RationalScalar.of(myList.size(), 2));
      for (int voice : IntRange.positive(split)) {
        int index = myList.get(voice);
        // myScore.myVoices.get(index).myStem = Stem.UP; // FIXME TPF
      }
      for (int voice : new IntRange(split, myList.size())) { // = split; voice < myList.size(); ++voice
        int index = myList.get(voice);
        // myScore.myVoices.get(index).myStem = Stem.DN; // FIXME TPF
      }
    }
  }

  public static void assignBestClef(Voice myVoice, Collection<Clef> mySet) {
    if (myVoice.navigableMap.isEmpty())
      return;
    // ---
    Ratio myRatio = myVoice.ivoryNotesRatio();
    double cmp = 100;
    // TODO TPF use ArgMin on list!
    Clef myBest = mySet.iterator().next();
    for (Clef myClef : mySet) {
      double dif = Math.abs(myClef.center_ivory.ivory() - myRatio.toDouble());
      if (dif < cmp) {
        myBest = myClef;
        cmp = dif;
      }
    }
    myVoice.clef = myBest;
  }

  /** for values of measure above 2, such as 12/4
   * 
   * @param myScore */
  public static void reasonableMeter(Score myScore) {
    int fac = 1;
    while (fac * 2 * 4 * myScore.quarter < myScore.measure())
      fac *= 2;
    if (1 < fac) {
      // System.out.println("reasonableMeter " + myScore.title + " " + fac);
      myScore.quarter *= fac;
      myScore.process.append("/quarter*=" + fac);
    }
  }
}
