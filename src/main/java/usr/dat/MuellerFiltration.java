// code by jph
package usr.dat;

import java.io.File;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.TreeMap;

import ch.alpine.bridge.math.SI;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.enc.ScoreIO;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.utl.ScoreMerge;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.ext.Lists;
import sys.mat.IntRange;

/** arrangement for my friend Mathias Mueller, according to his idea
 * "[...] also zb 32+16tel midikanal1, 8tel+4tel midikanal2, halbe+ganze noten kanal3" */
public class MuellerFiltration {
  /** @param myScore
   * @param voice
   * @param pack drops empty channels
   * @return */
  public static Score from(Score myScore, int voice, boolean pack) {
    Score myClone = new Score();
    myClone.takesHeaderFrom(myScore);
    // myClone.mySourceTag = new Tag(Musedata.Selfmade, myScore.mySourceTag.myString + "_voice" + voice);
    myClone.title = myScore.title + ", voice " + voice;
    NavigableMap<Integer, Integer> myNavigableMap = new TreeMap<>();
    List<Integer> myList = myScore.division.getList();
    myList = Lists.rest(myList); // remove measure
    Collections.reverse(myList);
    ScoreArray myScoreArray = new ScoreArray(myList.size(), myScore.ticks());
    final Voice myVoice = myScore.voices.get(voice);
    int channel = 0;
    for (int myInt : myList) {
      myNavigableMap.put(myInt, channel++); // {1=1, 2=2, 4=3, 12=4, 24=5}
      myClone.voices.add(new Voice());
    }
    for (Entry<Integer, Torrent> myEntry : myVoice) {
      int ticks = myEntry.getKey();
      for (Note note : myEntry.getValue()) {
        myScoreArray.set(myNavigableMap.lowerEntry(note.ticks() + 1).getValue(), ticks, note);
        ticks += note.ticks();
      }
    }
    new ScoreMerge(myScoreArray).updateVoices(myClone);
    if (pack) {
      Iterator<Voice> myIterator = myClone.voices.iterator();
      while (myIterator.hasNext()) {
        if (myIterator.next().navigableMap.isEmpty())
          myIterator.remove();
      }
    }
    return myClone;
  }

  public static void exportToMidi(File myDirectory, String name, Score myScore, boolean exportOriginal) {
    Scalar bpm = myScore.bpm;
    myScore.bpm = SI.PER_MINUTE.equipWithUnit(120);
    if (exportOriginal)
      ScoreIO.write(Encoding.MIDI, myDirectory.toPath(), name + "_orig_q120", myScore, null);
    for (int voice : IntRange.positive(myScore.voices()))
      ScoreIO.write(Encoding.MIDI, myDirectory.toPath(), name + "_voice" + voice, MuellerFiltration.from(myScore, voice, false), null);
    myScore.bpm = bpm;
  }
}
