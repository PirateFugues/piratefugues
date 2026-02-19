// code by jph
package tpf.enc.put.depr;

import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map.Entry;

import ch.alpine.sonata.Note;
import ch.alpine.sonata.Pitch;
import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.enc.api.DiatonicPrecision;
import ch.alpine.sonata.enc.api.ExportScoreFormat;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.utl.ScoreOps;
import ch.alpine.tensor.ext.PathName;
import sys.mat.IntRange;

class MatlabFormat implements ExportScoreFormat, //
    DiatonicPrecision {
  @Override
  public void put(Path file, Score score, Object object) throws Exception {
    file.getParent().toFile().mkdir();
    PathName myFilename = PathName.of(file);
    try (PrintStream printStream = new PrintStream(Files.newOutputStream(file))) {
      printStream.println("function score=" + myFilename.title());
      printStream.println("% exported by ThePirateFugues");
      printStream.println("score.title=" + toMString(score.title) + ";");
      printStream.println("score.comment=" + toMString(score.comment) + ";");
      printStream.println("score.quarter=" + score.quarter + "; % ticks per quarter");
      printStream.println("score.division=" + score.division + "; % ticks in measure = " + score.measure());
      printStream.println("score.keySignature=" + score.keySignature.type() + "; % " + score.keySignature);
      printStream.println("score.keyMode=" + toMString(score.keyMode().toString()) + ";");
      printStream.println("score.bpm=" + score.bpm + ";");
      printStream.println("r=NaN;");
      ScoreArray myScoreArray = ScoreOps.create(score);
      printStream.println("% voices = " + myScoreArray.voices());
      printStream.println("% ticks = " + myScoreArray.ticks());
      // ---
      printStream.println("score.data=[");
      for (int ticks : IntRange.positive(myScoreArray.ticks())) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int voice : IntRange.positive(myScoreArray.voices())) {
          Pitch myPitch = myScoreArray.getPitch(voice, ticks);
          stringBuilder.append(myPitch == null ? "r " : myPitch.pitch() + " ");
        }
        printStream.println(stringBuilder.toString().trim());
      }
      printStream.println("]';");
      // ---
      printStream.println("score.notes=[ % voice tick pitch alter length");
      for (Entry<ScoreEntry, Note> entry : ScoreOps.getNoteEntries(score).entrySet()) {
        ScoreEntry scoreEntry = entry.getKey();
        Note note = entry.getValue();
        printStream.println(String.format("%d %d %d %d %d", //
            scoreEntry.voice(), //
            scoreEntry.ticks(), //
            note.tone().pitch(), //
            note.tone().diatoneAlter().alter().delta(), //
            note.ticks()));
      }
      printStream.println("];");
      // ---
      printStream.println("score.motif=[ % voice tick numel");
      for (int voice : IntRange.positive(score.voices()))
        for (Entry<Integer, Integer> myEntry : score.voices.get(voice).motif.entrySet())
          printStream.println(String.format("%d %d %d", voice, myEntry.getKey(), myEntry.getValue()));
      printStream.println("];");
    }
  }

  private static String toMString(CharSequence charSequence) {
    return '\'' + charSequence.toString().replace('\'', '\"') + '\'';
  }
}
