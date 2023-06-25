// code by jph
package tpf.enc;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.Map.Entry;

import eng.Dynamics;
import eng.FiguredBass;
import eng.Hepta;
import eng.Note;
import eng.Ornament;
import eng.ScoreEntry;
import eng.Torrent;
import eng.Triad;
import eng.Voice;
import sys.mat.IntRange;
import tmp.Manager;
import tpf.dep.Score;

class NativeWriter {
  void put(File file, Score score) throws Exception {
    try (Writer writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), Manager.CHARSET))) {
      writer.write("Score.Title=" + score.title + "\n");
      writer.write("Score.Comment=" + score.comment + "\n");
      writer.write("Score.KeySignature=" + score.keySignature.type() + "\n");
      writer.write("Score.KeyMode=" + score.keyMode() + "\n");
      writer.write("Score.Quarter=" + score.quarter + "\n");
      writer.write("Score.Atom=" + score.atom + "\n");
      writer.write("Score.Division=" + score.division + "\n");
      writer.write("Score.Period=" + score.period + "\n");
      writer.write("Score.Bpm=" + score.bpm + "\n");
      int count = 0;
      for (Voice voice : score.voices) {
        String string = "Voice[" + count + "].";
        writer.write(string + "Clef=" + voice.clef + "\n");
        // myWriter.write(myString + "Stem=" + myVoice.myStem + "\n");
        writer.write(string + "Channel=" + voice.channel + "\n");
        // int instn = 0;
        for (Entry<Integer, Torrent> entry : voice) {
          // myWriter.write(myString + "Instance[" + instn + "]=" + myEntry.getKey() + "\n"); // line only here for legacy compatibility
          writer.write("! VoiceInstance " + count + " " + entry.getKey() + "\n");
          for (Note note : entry.getValue())
            writer.write("! " + note + "\n");
          // ++instn;
        }
        ++count;
      }
      for (Entry<Integer, Triad> entry : score.triad.entrySet())
        writer.write("Chord@" + entry.getKey() + "=" + entry.getValue() + "\n");
      // ---
      for (Entry<Integer, Hepta> entry : score.hepta.entrySet())
        writer.write("Hepta@" + entry.getKey() + "=" + entry.getValue() + "\n");
      // ---
      for (int voice : IntRange.positive(score.voices())) {
        for (Entry<Integer, Ornament> entry : score.voices.get(voice).shake.entrySet()) {
          ScoreEntry myScoreEntry = new ScoreEntry(entry.getKey(), voice);
          writer.write("Shake" + myScoreEntry + "=" + entry.getValue() + "\n");
        }
        // ---
        for (Entry<Integer, Dynamics> entry : score.voices.get(voice).press.entrySet()) {
          ScoreEntry myScoreEntry = new ScoreEntry(entry.getKey(), voice);
          writer.write("Press" + myScoreEntry + "=" + entry.getValue() + "\n");
        }
        // ---
        for (Entry<Integer, String> entry : score.voices.get(voice).lyric.entrySet()) {
          ScoreEntry myScoreEntry = new ScoreEntry(entry.getKey(), voice);
          writer.write("Lyric" + myScoreEntry + "=" + entry.getValue() + "\n");
        }
        // ---
        for (Entry<Integer, Integer> entry : score.voices.get(voice).motif.entrySet()) {
          ScoreEntry myScoreEntry = new ScoreEntry(entry.getKey(), voice);
          writer.write("Motif" + myScoreEntry + "=" + entry.getValue() + "\n");
        }
        // ---
        for (Entry<Integer, FiguredBass> entry : score.voices.get(voice).fbass.entrySet()) {
          ScoreEntry myScoreEntry = new ScoreEntry(entry.getKey(), voice);
          writer.write("Fbass" + myScoreEntry + "=" + entry.getValue() + "\n");
        }
      }
      // ---
      for (Entry<Integer, String> entry : score.text.entrySet())
        writer.write("Text@" + entry.getKey() + "=" + entry.getValue() + "\n");
    }
  }
}
