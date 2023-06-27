// code by jph
package usr.ana;

import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map.Entry;

import eng.Clef;
import eng.Torrent;
import eng.Voice;
import eng.enc.utl.ChordCoverage;
import eng.enc.utl.ScoreChords;
import eng.hrm.Theory;
import eng.scr.Score;
import eng.tri.Chord;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.eng.mod.ScoreChordsExt;
import tpf.utl.ext.Normalization;

class ThemeScore {
  public ThemeScore(Score score, Collection<Integer> myCollection) {
    Normalization.keySignature0(score);
    ScoreChords in = ScoreChords.instance(Theory.getChromaticTheory(score.keySignature));
    ScoreChords myScoreChords = ScoreChordsExt.updateCoverage(in, score);
    for (Entry<Chord, ChordCoverage> myEntry : myScoreChords.map.entrySet()) {
      Chord chord = myEntry.getKey();
      ChordCoverage myChordCoverage = myEntry.getValue();
      for (int myInt : myChordCoverage.navigableMap.keySet())
        score.triad.put(myInt, chord.triad());
    }
    // ---
    for (Voice myVoice : score.voices) {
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
