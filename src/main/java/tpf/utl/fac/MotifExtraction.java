// code by jph
package tpf.utl.fac;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.enc.Analysis;
import ch.alpine.sonata.scr.Repertoire;
import ch.alpine.sonata.scr.Score;
import sys.mat.IntRange;

public class MotifExtraction {
  // ??? does not prioritize by ticks, but voice!? wtc108
  // FIXME TPF does not do it's purpose; use myScore.period;
  public static void repertoire(Score myScore) {
    myScore.clearMotifs();
    int repertoireSize;
    int allNotes = (int) myScore.allNotes().count();
    Analysis.assertTicksValid(myScore);
    List<Voice> voices = new ArrayList<>();
    for (Voice myVoice : myScore.voices) {
      Voice myNew = new Voice();
      myNew.clef = myVoice.clef;
      voices.add(myNew);
    }
    Repertoire myRepertoire = new Repertoire(myScore.division.valueAtSafe(myScore.period));
    do {
      repertoireSize = myRepertoire.size(); // while this keeps growing
      SortedSet<StringAbstract> myAbstracts = new TreeSet<>();
      SortedSet<StringBeacon> myBeacons = new TreeSet<>();
      int code_size = 4; // 4 notes minimum in redundant material
      {
        Set<String> myUnique = new HashSet<>(); // AbstractId -> BeaconString
        // BEGIN: generate ordered set of materials in score
        for (int voice : IntRange.positive(myScore.voices()))
          for (Entry<Integer, Torrent> myEntry : myScore.voices.get(voice)) {
            StringBeacon myBeacon = new StringBeacon(myEntry.getKey(), voice, myEntry.getValue()); // create new instances of notes to manipulate as material
            myAbstracts.add(myBeacon);
            String myString = myBeacon.beacon(code_size);
            if (myString != null && myUnique.add(myString))
              myBeacons.add(myBeacon); // possibly a true material
          }
      }
      // END: generate ordered set of materials in score
      // BEGIN: check if beacon has several manifestations, if so create instance right away
      // BEGIN: initial procedure to inject instances into score
      for (StringBeacon myBeacon : myBeacons)
        if (myBeacon.isFree(code_size, 0)) {
          for (StringAbstract myAbstract : myAbstracts)
            myAbstract.manifest(code_size, myBeacon);
          int count = 0;
          for (Entry<StringAbstract, Set<Integer>> myEntry : myBeacon.myMap.entrySet())
            count += myEntry.getValue().size();
          if (0 < count) { // should be 0, because we definitively add the beacon
            myBeacon.manifest(code_size, myBeacon, 0); //
            myBeacon.mySize = code_size;
            // throw new RuntimeException();
            // FIXME TPF stop here
            Torrent myInstance = null; // myRepertoire.appendEmpty();
            myInstance.list = myBeacon.torrent.list; // at this point only reference, while at the very end, the notes will be dupicated
            for (Entry<StringAbstract, Set<Integer>> myEntry : myBeacon.myMap.entrySet()) {
              StringAbstract myAbstract = myEntry.getKey();
              for (Integer myInteger : myEntry.getValue()) {
                count = myAbstract.ticks() + myAbstract.torrent.ticksBeforeNote(myInteger);
                Torrent torrent = Torrent.from(myAbstract.torrent.list.subList(myInteger, myInteger + code_size)); // , myInstance.myAttributes
                voices.get(myAbstract.voice()).navigableMap.put(count, torrent);
                // myInstance.myAttributes.mySortedSet.add(myScore.myDivision.modMeasure(count));
              }
            }
          }
        }
      // END: initial procedure to inject instances into score
      // BEGIN: extend instances
      boolean hasDuplicates;
      do {
        hasDuplicates = false;
        ++code_size;
        for (StringBeacon myBeacon : myBeacons) {
          if (myBeacon.canExtend(code_size)) {
            int count = 0;
            for (Entry<StringAbstract, Set<Integer>> myEntry : myBeacon.myMap.entrySet())
              for (Integer myInteger : myEntry.getValue())
                if (myEntry.getKey().takes(code_size, myBeacon, myInteger))
                  ++count;
            if (1 < count) { // CHECK: if (1<count) beacon itself does not count
              myBeacon.mySize = code_size;
              for (Entry<StringAbstract, Set<Integer>> myEntry : myBeacon.myMap.entrySet()) {
                StringAbstract myAbstract = myEntry.getKey();
                for (Integer myInteger : myEntry.getValue())
                  if (myAbstract.takes(code_size, myBeacon, myInteger)) {
                    hasDuplicates = true;
                    Torrent torrent = voices.get(myAbstract.voice()).navigableMap.get(myAbstract.ticks() + myAbstract.torrent.ticksBeforeNote(myInteger));
                    torrent.list.add(myAbstract.torrent.list.get(myInteger + code_size - 1).copy());
                    myAbstract.reserved[myInteger + code_size - 1] = true;
                  }
              }
            }
          }
        }
      } while (hasDuplicates);
      // END: extend instances
      // BEGIN: remove instances in THIS but add remaining pieces and bits
      for (StringAbstract myAbstract : myAbstracts) {
        myScore.voices.get(myAbstract.voice()).navigableMap.remove(myAbstract.ticks());
        int length;
        for (Entry<Integer, Integer> myEntry : myAbstract.segmentation().entrySet()) {
          length = myEntry.getValue() - myEntry.getKey();
          Torrent torrent = Torrent.from(myAbstract.torrent.list.subList(myEntry.getKey(), myEntry.getValue()));
          if (length < 4 || repertoireSize == myRepertoire.size())
            voices.get(myAbstract.voice()).navigableMap.put(myAbstract.ticks() + myAbstract.torrent.ticksBeforeNote(myEntry.getKey()), torrent);
          else
            myScore.voices.get(myAbstract.voice()).navigableMap.put(myAbstract.ticks() + myAbstract.torrent.ticksBeforeNote(myEntry.getKey()), torrent);
        }
      }
      // END
      // BEGIN: truncate beacons to maximum size present in score
      for (StringBeacon myBeacon : myBeacons) {
        int c1 = myBeacon.torrent.list.size();
        for (int c0 = myBeacon.mySize; c0 < c1; ++c0)
          myBeacon.torrent.list.remove(myBeacon.mySize);
      }
      // END: truncate beacons to maximum size present in score
    } while (repertoireSize != myRepertoire.size());
    // ---
    for (int voice : IntRange.positive(voices.size())) {
      Voice myVoiceOld = myScore.voices.get(voice);
      Voice myVoiceNew = voices.get(voice);
      for (int ticks : myVoiceOld.navigableMap.keySet())
        if (!myVoiceNew.navigableMap.containsKey(ticks))
          throw new RuntimeException("ticks " + ticks + " not contained in new voice");
      myVoiceOld.navigableMap.putAll(voices.get(voice).navigableMap);
    }
    // // myScore.myVoices = myVoices; // does not preserve clef ... however, repertoire() is used at times of import, and the dressing of voices is done
    // afterwards anyways
    // for (Torrent myInstance : myRepertoire.myList)
    // myInstance.myList = myInstance.cloneTorrent().myList;
    if (allNotes != myScore.allNotes().count())
      throw new RuntimeException("notes slipped during motif extraction: " + allNotes + " -> " + myScore.allNotes().count());
    myRepertoire.factor(myScore.voices); // because factor() is applied during score editing
    // Factorization.factor(myScore);
  }
}
