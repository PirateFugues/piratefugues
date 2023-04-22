// code by jph
package tpf.enc;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.Map.Entry;

import sys.Manager;
import sys.mat.IntRange;
import tpf.eng.FiguredBass;
import tpf.eng.Note;
import tpf.eng.Triad;
import tpf.eng.dia.Hepta;
import tpf.eng.mus.Dynamics;
import tpf.eng.mus.Ornament;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreEntry;
import tpf.eng.mus.Voice;
import tpf.syn.Torrent;

class NativeWriter {
  void put(File file, Score score) throws Exception {
    try (Writer writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), Manager.CHARSET))) {
      writer.write("Score.Title=" + score.title + "\n");
      writer.write("Score.Comment=" + score.comment + "\n");
      writer.write("Score.KeySignature=" + score.keySignature.type() + "\n");
      writer.write("Score.KeyMode=" + score.keyMode + "\n");
      writer.write("Score.Quarter=" + score.quarter + "\n");
      writer.write("Score.Atom=" + score.atom + "\n");
      writer.write("Score.Division=" + score.division + "\n");
      writer.write("Score.Period=" + score.period + "\n");
      writer.write("Score.Bpm=" + score.bpm + "\n");
      int count = 0;
      for (Voice myVoice : score.voices) {
        String myString = "Voice[" + count + "].";
        writer.write(myString + "Clef=" + myVoice.clef + "\n");
        // myWriter.write(myString + "Stem=" + myVoice.myStem + "\n");
        writer.write(myString + "Channel=" + myVoice.channel + "\n");
        // int instn = 0;
        for (Entry<Integer, Torrent> myEntry : myVoice) {
          // myWriter.write(myString + "Instance[" + instn + "]=" + myEntry.getKey() + "\n"); // line only here for legacy compatibility
          writer.write("! VoiceInstance " + count + " " + myEntry.getKey() + "\n");
          for (Note myNote : myEntry.getValue())
            writer.write("! " + myNote + "\n");
          // ++instn;
        }
        ++count;
      }
      for (Entry<Integer, Triad> myEntry : score.triad.entrySet())
        writer.write("Chord@" + myEntry.getKey() + "=" + myEntry.getValue() + "\n");
      // ---
      for (Entry<Integer, Hepta> myEntry : score.hepta.entrySet())
        writer.write("Hepta@" + myEntry.getKey() + "=" + myEntry.getValue() + "\n");
      // ---
      for (int voice : new IntRange(score.voices())) {
        for (Entry<Integer, Ornament> myEntry : score.voices.get(voice).shake.entrySet()) {
          ScoreEntry myScoreEntry = new ScoreEntry(myEntry.getKey(), voice);
          writer.write("Shake" + myScoreEntry + "=" + myEntry.getValue() + "\n");
        }
        // ---
        for (Entry<Integer, Dynamics> myEntry : score.voices.get(voice).press.entrySet()) {
          ScoreEntry myScoreEntry = new ScoreEntry(myEntry.getKey(), voice);
          writer.write("Press" + myScoreEntry + "=" + myEntry.getValue() + "\n");
        }
        // ---
        for (Entry<Integer, String> myEntry : score.voices.get(voice).lyric.entrySet()) {
          ScoreEntry myScoreEntry = new ScoreEntry(myEntry.getKey(), voice);
          writer.write("Lyric" + myScoreEntry + "=" + myEntry.getValue() + "\n");
        }
        // ---
        for (Entry<Integer, Integer> myEntry : score.voices.get(voice).motif.entrySet()) {
          ScoreEntry myScoreEntry = new ScoreEntry(myEntry.getKey(), voice);
          writer.write("Motif" + myScoreEntry + "=" + myEntry.getValue() + "\n");
        }
        // ---
        for (Entry<Integer, FiguredBass> myEntry : score.voices.get(voice).fbass.entrySet()) {
          ScoreEntry myScoreEntry = new ScoreEntry(myEntry.getKey(), voice);
          writer.write("Fbass" + myScoreEntry + "=" + myEntry.getValue() + "\n");
        }
      }
      // ---
      for (Entry<Integer, String> myEntry : score.text.entrySet())
        writer.write("Text@" + myEntry.getKey() + "=" + myEntry.getValue() + "\n");
    }
  }
}
