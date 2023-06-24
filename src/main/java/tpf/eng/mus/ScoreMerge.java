// code by jph
package tpf.eng.mus;

import java.util.List;
import java.util.NavigableMap;

import eng.ChromaticScale;
import eng.Clef;
import eng.Diatone;
import eng.Note;
import eng.Pitch;
import eng.ScoreArray;
import eng.Tone;
import eng.Torrent;
import eng.Voice;
import sys.mat.IntRange;
import tpf.dep.Score;
import tpf.eng.sca.Heptas;

public class ScoreMerge { // TODO TPF please document
  final ScoreArray scoreArray;

  public ScoreMerge(ScoreArray scoreArray) {
    this.scoreArray = scoreArray;
  }

  /** @param score 1) can be empty, 2) */
  public void updateVoices(Score score) {
    updateVoices(Heptas.getCoverMap(score), score.voices);
  }

  private void updateVoices(NavigableMap<Integer, ChromaticScale> navigableMap, List<Voice> list) {
    int index = 0;
    for (Voice voice : list) {
      Voice temp = getVoice(navigableMap, voice.clef, index++);
      voice.navigableMap.clear();
      voice.navigableMap.putAll(temp.navigableMap);
    }
  }

  private Voice getVoice(NavigableMap<Integer, ChromaticScale> navigableMap, Clef clef, int voice) {
    Voice myVoice = new Voice();
    myVoice.clef = clef;
    boolean sticky = false;
    Note note = new Note(Tone.mod12(Diatone.c, 0), 1); // dummy init to prevent compiler warning/error
    Torrent torrent = new Torrent();
    for (int ticks : IntRange.positive(scoreArray.ticks())) {
      Pitch pitch = scoreArray.getPitch(voice, ticks);
      if (pitch != null) {
        boolean myBoolean = pitch.isHits(); // getBoolean(voice, c1);
        if (sticky) {
          if (myBoolean) {
            note = navigableMap.lowerEntry(ticks + 1).getValue().getNote(pitch.pitch(), 1);
            torrent.list.add(note);
          } else {
            if (pitch.pitch() != note.getTone().pitch) {
              // this is an important check, add fixme if commented out
              System.out.println(toString());
              throw new RuntimeException("pitch has changed: " + pitch + " != " + note.getTone().pitch);
            }
            note.setTicks(note.getTicks() + 1);
          }
        } else {
          if (!myBoolean) {
            // this is an important check, add fixme if commented out
            System.out.println(toString());
            throw new RuntimeException("boolean should be true at (" + voice + ", " + ticks + ")");
          }
          note = navigableMap.lowerEntry(ticks + 1).getValue().getNote(pitch.pitch(), 1);
          torrent = new Torrent();
          torrent.list.add(note);
          myVoice.navigableMap.put(ticks, torrent);
        }
      }
      sticky = pitch != null;
    }
    return myVoice;
  }
}
