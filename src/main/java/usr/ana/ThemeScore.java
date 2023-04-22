// code by jph
package usr.ana;

import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map.Entry;

import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.eng.Chord;
import tpf.eng.hrm.ChordCoverage;
import tpf.eng.hrm.ScoreChords;
import tpf.eng.hrm.Theory;
import tpf.eng.mus.Clef;
import tpf.eng.mus.Score;
import tpf.eng.mus.Voice;
import tpf.syn.Torrent;
import tpf.utl.Normalization;

class ThemeScore {
  public ThemeScore(Score myScore, Collection<Integer> myCollection) {
    Normalization.keySignature0(myScore);
    ScoreChords myScoreChords = ScoreChords.instance(Theory.getChromaticTheory(myScore.keySignature)).updateCoverage(myScore);
    for (Entry<Chord, ChordCoverage> myEntry : myScoreChords.map.entrySet()) {
      Chord myChord = myEntry.getKey();
      ChordCoverage myChordCoverage = myEntry.getValue();
      for (int myInt : myChordCoverage.navigableMap.keySet())
        myScore.triad.put(myInt, myChord.triad);
    }
    // ---
    for (Voice myVoice : myScore.voices) {
      myVoice.clef = Clef.TREBLE;
      Iterator<Entry<Integer, Torrent>> myIterator = myVoice.iterator();
      while (myIterator.hasNext()) {
        Entry<Integer, Torrent> myEntry = myIterator.next();
        int index = myEntry.getValue().attributes.getIndex();
        if (!myCollection.contains(index))
          myIterator.remove();
        else {
          Torrent myTorrent = myEntry.getValue();
          double mea = (myTorrent.meanPitch() - 11) / 12;
          myTorrent.transposeByOctave((int) Math.round(-mea));
        }
      }
    }
    // ---
    // new ExportOptionsDialog(null, new ExportOptions(myScore));
    // Format.LILYPOND.putScore(myScore);
    // (new File("put/lilypond", myScore.mySourceTag.myString + ".ly"), myScore);
  }

  public static void main(String[] args) {
    Score myScore = ScoreIO.read(Tag.findByTitle("wtc108"));
    // System.out.println("ok "+myScore);
    new ThemeScore(myScore, Arrays.asList(0, 2, 5));
  }
}
