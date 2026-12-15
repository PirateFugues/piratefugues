// code by jph
package tpf.enc.put.depr;

import java.io.File;
import java.nio.file.Path;

import ch.alpine.bridge.io.ZipDirectory;
import ch.alpine.bridge.midi.Midi;
import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.enc.ScoreIO;
import ch.alpine.sonata.enc.api.DiatonicPrecision;
import ch.alpine.sonata.enc.api.ExportScoreFormat;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.seq.MidiMiscellaneous;
import ch.alpine.sonata.seq.MidiSequence;
import ch.alpine.sonata.seq.PostponedSequence;
import ch.alpine.sonata.tri.cho.ChordScoreEmit;
import ch.alpine.tensor.ext.PathName;
import sys.io.DeleteDirectoryWrap;
import tpf.mid.vst.VirtualStudios;
import usr.dat.MuellerFiltration;

public class ZipFormat implements ExportScoreFormat, //
    DiatonicPrecision {
  private static final boolean compress = true;
  private static final int max_count = 50;
  private static final int velocity = 64;

  /** @param score
   * @param velocity is between 0 and 127
   * @param excludeCommon to exclude notes of chords that already exist at the same time in score
   * @return score with notes of myScore as well as notes of chords */
  static Score ensembleCopy(Score score, int channel, int velocity) {
    Score clone = score.cloneScore();
    clone.voices.addAll(ChordScoreEmit.accompaniment( //
        clone, VirtualStudios.getDefault().createChordScore(), false, velocity).voices);
    return clone;
  }

  @Override
  public void put(final Path file, Score score, Object object) throws Exception {
    final PathName filename = PathName.of(file);
    Path directory = filename.withExtension("");
    System.out.println("delete files in " + directory);
    DeleteDirectoryWrap.of(directory, 1, max_count);
    directory.toFile().mkdirs();
    ScoreIO.write(Encoding.NATIVE, directory, filename.title(), score, object);
    ScoreIO.write(Encoding.MIDI, directory, filename.title(), score, object);
    {
      MidiSequence midiSequence = new PostponedSequence(score, score.voices);
      Midi.write(midiSequence.getSequence(), file.getParent().resolve(filename.title() + "_recording.mid"));
    }
    { // export EnsembleSequence even if chords is empty
      Score myClone = ensembleCopy(score, score.voices(), velocity);
      MidiSequence midiSequence = new PostponedSequence(myClone, myClone.voices);
      Midi.write(midiSequence.getSequence(), directory.resolve(filename.title() + "_playback.mid"));
    }
    MidiMiscellaneous.bulk(directory, filename.title(), score);
    {
      File myDirectorySub = directory.resolve("filtration").toFile();
      myDirectorySub.mkdir();
      MuellerFiltration.exportToMidi(myDirectorySub, filename.title(), score, false);
    }
    ScoreIO.write(Encoding.LILYPOND_PDF, directory, filename.title(), score, null);
    for (File entry : directory.toFile().listFiles()) {
      String ext = PathName.of(entry.toPath()).extension();
      if (ext.equals("bat") || ext.equals("log") || ext.equals("svg") || ext.equals("png")) {
        System.out.println("delete " + entry);
        entry.delete();
      }
    }
    ScoreIO.write(Encoding.MUSIC_MXL, directory, filename.title(), score, null);
    if (compress)
      try {
        ZipDirectory.of(directory, filename.withExtension("zip"));
        System.out.println("delete files in " + directory);
        DeleteDirectoryWrap.of(directory, 1, max_count);
      } catch (Exception exception) {
        exception.printStackTrace();
      }
  }
  // @Override
  // public Set<ExportParam> getExportParams() {
  // return EnumSet.of(ExportParam.PARTITION, ExportParam.PARTIAL, ExportParam.COLOR, ExportParam.INDEX, ExportParam.CHORD, ExportParam.LYRIC);
  // }
}
