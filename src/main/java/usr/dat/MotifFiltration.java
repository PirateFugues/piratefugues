// code by jph
package usr.dat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;

import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.enc.ScoreIO;
import ch.alpine.sonata.scr.Score;
import tpf.cfg.ExportStatic;
import tpf.dat.Tag;
import tpf.dat.TagIO;

/** not sure what this class was originally intended to do */
class MotifFiltration {
  private List<Score> list = new LinkedList<>();

  public MotifFiltration(Score score, List<Set<Integer>> mySets) {
    List<Voice> voices = new ArrayList<>();
    for (Voice voice : score.voices) {
      Voice clone = new Voice();
      clone.clef = voice.clef;
      clone.navigableMap.putAll(voice.navigableMap);
      voices.add(clone);
    }
    System.out.println("original " + score.allNotes().count());
    int index = 0;
    for (Set<Integer> mySet : mySets) {
      Score myClone = new Score();
      myClone.takesHeaderFrom(score);
      // myClone.mySourceTag = new Tag(Musedata.Selfmade, myScore.mySourceTag.myString + "_motif" + index);
      myClone.title = score.title + ", motif " + index;
      myClone.voices = from(voices, mySet);
      list.add(myClone);
      System.out.println(myClone.allNotes().count());
      ++index;
    }
    // append all remaining notes
    Score myClone = new Score();
    myClone.takesHeaderFrom(score);
    // myClone.mySourceTag = new Tag(Musedata.Selfmade, myScore.mySourceTag.myString + "_remain");
    myClone.title = score.title + ", remainder";
    myClone.voices = voices;
    list.add(myClone);
    System.out.println("remainder " + myClone.allNotes().count());
  }

  static List<Voice> from(List<Voice> myVoices, Set<Integer> mySet) {
    List<Voice> myList = new ArrayList<>();
    for (Voice myVoice : myVoices) {
      Voice myClone = new Voice();
      myClone.clef = myVoice.clef;
      Iterator<Entry<Integer, Torrent>> myIterator = myVoice.navigableMap.entrySet().iterator();
      while (myIterator.hasNext()) {
        Entry<Integer, Torrent> myEntry = myIterator.next();
        if (mySet.contains(myEntry.getValue().attributes.getIndex())) {
          myClone.navigableMap.put(myEntry.getKey(), myEntry.getValue().cloneTorrent());
          myIterator.remove();
        }
      }
      if (!myClone.navigableMap.isEmpty())
        myList.add(myClone);
    }
    return myList;
  }

  public void exportMidi(String myString) {
    int count = 0;
    for (Score myScore : list)
      ScoreIO.write(Encoding.MIDI, ExportStatic.INSTANCE.getExportBranch("midi").toPath(), myString + ++count, myScore, null);
  }

  public static void preprogram(String myString, Integer[][] myInteger) {
    List<Set<Integer>> myList = new LinkedList<>();
    for (Integer[] myArray : myInteger)
      myList.add(new HashSet<>(List.of(myArray)));
    System.out.println(myList);
    new MotifFiltration(TagIO.read(Tag.findByTitle(myString)), myList).exportMidi(myString);
  }

  public static void someStuff() {
    preprogram("massh_03a", new Integer[][] { { 0 } });
    preprogram("wtc102", new Integer[][] { { 0, 7, 8, 9, 4 } });
    preprogram("wtc104", new Integer[][] { { 0, 4, 5 }, { 3 } });
    preprogram("wtc105", new Integer[][] { { 0 }, { 7 } });
    preprogram("wtc106", new Integer[][] { { 0, 4 }, { 1 } });
    preprogram("wtc108", new Integer[][] { { 0, 2, 5 }, { 12 } });
    preprogram("wtc109", new Integer[][] { { 0, 3 } });
    preprogram("wtc110", new Integer[][] { { 0 }, { 1 } });
    preprogram("wtc113", new Integer[][] { { 0, 1 }, { 3 }, { 4 } });
    preprogram("wtc114", new Integer[][] { { 1, 2 }, { 0 }, { 4 } });
    preprogram("wtc116", new Integer[][] { { 0, 2 }, { 1 }, { 4, 6 } });
    preprogram("wtc203", new Integer[][] { { 0, 3, 5, 8 }, { 1, 7 }, { 4 } });
    preprogram("wtc205", new Integer[][] { { 0 }, { 1 }, { 2 } });
    preprogram("wtc206", new Integer[][] { { 0, 5, 6 }, { 1 }, { 2 }, { 3 } });
    preprogram("wtc208", new Integer[][] { { 0, 2 } });
    preprogram("wtc215", new Integer[][] { { 0 }, { 1 }, { 2 } });
    preprogram("wtc218", new Integer[][] { { 0, 7, 3 }, { 8 } });
    preprogram("wtc219", new Integer[][] { { 0, 1 } });
    preprogram("wtc223", new Integer[][] { { 0 }, { 1 } });
    preprogram("aof01", new Integer[][] { { 0, 3 } });
    preprogram("aof03", new Integer[][] { { 0 }, { 5 } });
    preprogram("aof05", new Integer[][] { { 0, 1 } });
    preprogram("aof06", new Integer[][] { { 0, 1, 3, 5 } });
    preprogram("aof07", new Integer[][] { { 0, 3, 5 }, { 9, 13 } });
  }
}
