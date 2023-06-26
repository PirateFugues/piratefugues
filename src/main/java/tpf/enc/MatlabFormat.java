// code by jph
package tpf.enc;

import java.io.File;
import java.io.PrintStream;
import java.util.Map.Entry;

import eng.Note;
import eng.Pitch;
import eng.ScoreArray;
import eng.ScoreEntry;
import sys.Filename;
import sys.mat.IntRange;
import tpf.ThePirateFugues;
import tpf.dep.Score;
import tpf.eng.mus.ScoreArrays;
import tpf.eng.mus.ScoreOps;

class MatlabFormat extends AbstractFormat implements DiatonicPrecision {
  @Override
  protected void put(File file, Score score, ExportOptions exportOptions) throws Exception {
    file.getParentFile().mkdir();
    Filename myFilename = new Filename(file);
    PrintStream printStream = new PrintStream(file);
    printStream.println("function score=" + myFilename.title());
    printStream.println("% exported by " + ThePirateFugues.class.getSimpleName());
    printStream.println("score.title=" + toMString(score.title) + ";");
    printStream.println("score.comment=" + toMString(score.comment) + ";");
    printStream.println("score.quarter=" + score.quarter + "; % ticks per quarter");
    printStream.println("score.division=" + score.division + "; % ticks in measure = " + score.measure());
    printStream.println("score.keySignature=" + score.keySignature.type() + "; % " + score.keySignature);
    printStream.println("score.keyMode=" + toMString(score.keyMode().toString()) + ";");
    printStream.println("score.bpm=" + score.bpm + ";");
    printStream.println("r=NaN;");
    ScoreArray myScoreArray = ScoreArrays.create(score);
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
      ScoreEntry myScoreEntry = entry.getKey();
      Note myNote = entry.getValue();
      printStream.println(String.format("%d %d %d %d %d", //
          myScoreEntry.voice(), //
          myScoreEntry.ticks(), //
          myNote.tone().pitch(), //
          myNote.tone().diatoneAlter().alter().delta(), //
          myNote.getTicks()));
    }
    printStream.println("];");
    // ---
    printStream.println("score.motif=[ % voice tick numel");
    for (int voice : IntRange.positive(score.voices()))
      for (Entry<Integer, Integer> myEntry : score.voices.get(voice).motif.entrySet())
        printStream.println(String.format("%d %d %d", voice, myEntry.getKey(), myEntry.getValue()));
    printStream.println("];");
    printStream.close();
  }

  private static String toMString(CharSequence charSequence) {
    return '\'' + charSequence.toString().replace('\'', '\"') + '\'';
  }
}
