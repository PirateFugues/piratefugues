// code by jph
package tpf.utl.ext;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import eng.Diatone;
import eng.Note;
import eng.ScoreArray;
import eng.Torrent;
import eng.jnt.ScoreJoint0;
import eng.scr.Score;
import eng.utl.ScoreOps;
import eng.utl.Stylist;
import eng.utl.TpfStatics;
import sys.mat.IntRange;
import sys.mat.Ratio;
import tpf.eng.sca.Transpose;

public enum Normalization {
  ;
  /** @param myScore to be transposed to C/a
   * @return can be used in scoreModel.transpose to playback at original pitch */
  public static void keySignature0(Score myScore) {
    Transpose.keySignature0(myScore.keySignature).scoreInstance(myScore);
    Stylist.defaultStyle(myScore);
  }

  public static void octave(Score myScore) {
    List<Note> myList = myScore.allNotes().collect(Collectors.toList());
    if (!myList.isEmpty()) {
      Ratio myRatio = new Ratio();
      for (Note note : myList) {
        myRatio.num += note.tone().pitch() * note.ticks();
        myRatio.den += note.ticks();
      }
      int octave = (int) Math.round((myScore.keySignature.tonic() - myRatio.toDouble()) / 12);
      for (Note note : myList)
        note.setTone(note.tone().transposeByOctaves(octave));
      Stylist.defaultStyle(myScore);
    }
  }

  public static int estimateTonic(final Score score, List<Long> myList) {
    myList.clear();
    ScoreArray myScoreArray = ScoreOps.create(score);
    ScoreJoint0 myScoreJoint0 = new ScoreJoint0(myScoreArray, 0, myScoreArray.ticks());
    myScoreJoint0.reduce();
    Map<Integer, Integer> myMap = myScoreJoint0.getPitchMap();
    int[] myInt = new int[12];
    long[] myLong = new long[12]; // result
    for (Entry<Integer, Integer> myEntry : myMap.entrySet())
      myInt[TpfStatics.mod12(myEntry.getKey())] += myEntry.getValue();
    long cmp = 0;
    int tonic = 0;
    for (int c0 : IntRange.positive(12)) { // assume tonica is c0
      for (Diatone diatone : Diatone.values())
        myLong[c0] += myInt[(diatone.white_delta() + c0) % 12];
      myList.add(myLong[c0]);
      if (cmp < myLong[c0]) {
        cmp = myLong[c0];
        tonic = (c0 + 6) % 12 - 6;
      }
      // myList.add(c0 + " " + myLong[c0]);
    }
    return tonic;
  }

  /** computes transpose delta to match myTorrent with myMaterial
   * 
   * @param myTorrent
   * @param myMaterial
   * @return */
  public static int estimateIvoryDelta(Torrent myTorrent, Torrent myMaterial) {
    int min = Math.min(myTorrent.list.size(), myMaterial.list.size());
    Ratio myRatio = new Ratio();
    for (int c0 : IntRange.positive(min)) {
      Note myNote = myTorrent.list.get(c0);
      myRatio.num += (myNote.tone().ivory().ivory() - myMaterial.list.get(c0).tone().ivory().ivory()) * myNote.ticks();
      myRatio.den += myNote.ticks();
    }
    return (int) Math.round(myRatio.toDouble());
  }
}
