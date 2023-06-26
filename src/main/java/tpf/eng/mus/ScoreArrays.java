package tpf.eng.mus;

import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableSet;
import java.util.TreeSet;

import eng.KeySignature;
import eng.Note;
import eng.Pitch;
import eng.ScoreArray;
import eng.Torrent;
import eng.Voice;
import sys.mat.IntRange;
import tpf.dep.Score;

public enum ScoreArrays {
  ;
  /** @param score
   * @return */
  public static ScoreArray create(Score score) {
    return create(score.voices, score.ticks());
  }

  public static ScoreArray create(List<Voice> voices, int ticks) {
    int ticks_test = 0;
    for (Voice voice : voices)
      ticks_test = Math.max(ticks_test, voice.ticks());
    if (ticks < ticks_test)
      System.out.println("warning in score array");
    ScoreArray scoreArray = new ScoreArray(voices.size(), ticks);
    int _voice = 0;
    for (Voice voice : voices) {
      for (Entry<Integer, Torrent> entry : voice)
        scoreArray.set(_voice, entry.getKey(), entry.getValue());
      ++_voice;
    }
    return scoreArray;
  }

  public static Torrent get(ScoreArray scoreArray, KeySignature keySignature, final int voice, int ticks, int max_length) {
    Torrent torrent = new Torrent();
    Note note = null;
    for (int ofs : IntRange.positive(max_length)) {
      Pitch pitch = scoreArray.getPitch(voice, ticks + ofs);
      if (pitch == null)
        break;
      if (pitch.isHits()) {
        note = new Note(keySignature.chromaticScale().getTone(pitch.pitch()), 1);
        torrent.list.add(note);
      } else //
      if (note != null)
        note.setTicks(note.getTicks() + 1);
      else
        throw new RuntimeException("torrent extraction must start on begin of note");
    }
    return torrent;
  }

  // ---
  public static NavigableSet<Integer> getAlts(List<Voice> voices) {
    NavigableSet<Integer> navigableSet = new TreeSet<>();
    for (Voice voice : voices)
      for (Entry<Integer, Torrent> entry : voice) {
        int ticks = entry.getKey();
        for (Note note : entry.getValue().list) {
          navigableSet.add(ticks);
          ticks += note.getTicks();
        }
        navigableSet.add(ticks);
      }
    return navigableSet;
  }
}
