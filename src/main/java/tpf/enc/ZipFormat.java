// code by jph
package tpf.enc;

import java.io.File;
import java.util.EnumSet;
import java.util.Set;

import javax.sound.midi.Sequence;

import ch.alpine.bridge.io.ZipDirectory;
import sys.Filename;
import sys.io.DeleteDirectoryWrap;
import tpf.eng.mus.Score;
import tpf.mid.cho.ChordScoreEmit;
import tpf.mid.seq.MidiSequence;
import tpf.mid.seq.PostponedSequence;
import tpf.mid.seq.VoicedSequence;
import tpf.mid.vst.VirtualStudios;
import usr.dat.MuellerFiltration;

class ZipFormat extends AbstractFormat implements DiatonicPrecision {
  private static final boolean compress = true;
  private static final int max_count = 50;
  private static final int velocity = 64;

  /** @param score
   * @param velocity is between 0 and 127
   * @param excludeCommon to exclude notes of chords that already exist at the same time in score
   * @return score with notes of myScore as well as notes of chords */
  static Score ensembleCopy(Score score, int channel, int velocity) {
    Score clone = score.cloneScore(); // myKeySignature.myChromaticScale.transposeCopy(myScore, 0);
    clone.voices.addAll(ChordScoreEmit.accompaniment( //
        clone, VirtualStudios.getDefault().createChordScore(), false, velocity).voices);
    return clone;
  }

  @Override
  public void put(final File file, Score score, final ExportOptions exportOptions) throws Exception {
    final Filename filename = new Filename(file);
    File directory = filename.withExtension(null);
    System.out.println("delete files in " + directory);
    DeleteDirectoryWrap.of(directory, 1, max_count);
    directory.mkdirs();
    Encoding.NATIVE.putScore(directory, filename.title(), score, exportOptions);
    Encoding.MIDI.putScore(directory, filename.title(), score, exportOptions);
    {
      MidiSequence midiSequence = new PostponedSequence(score, score.voices);
      midiSequence.setText(exportOptions.lyric);
      Sequence sequence = MidiSequence.createFrom(midiSequence);
      MidiFormat.write(sequence, new File(file.getParentFile(), filename.title() + "_recording.mid"));
    }
    { // export EnsembleSequence even if chords is empty
      Score myClone = ensembleCopy(score, score.voices(), velocity);
      MidiSequence midiSequence = new PostponedSequence(myClone, myClone.voices);
      midiSequence.setText(exportOptions.lyric);
      Sequence sequence = MidiSequence.createFrom(midiSequence);
      MidiFormat.write(sequence, new File(directory, filename.title() + "_playback.mid"));
    }
    VoicedSequence.bulk(directory, filename.title(), score);
    {
      File myDirectorySub = new File(directory, "filtration");
      myDirectorySub.mkdir();
      MuellerFiltration.exportToMidi(myDirectorySub, filename.title(), score, false);
    }
    {
      ExportOptions myExportDefaults = new ExportOptions(score);
      String partition = exportOptions.partition;
      exportOptions.partition = myExportDefaults.partition_default;
      Encoding.LILYPOND.putScore(directory, filename.title(), score, exportOptions);
      String myString = myExportDefaults.partition_separate;
      if (!exportOptions.partition.equals(myString)) {
        exportOptions.partition = myString;
        Encoding.LILYPOND.putScore(directory, filename.title() + "_voices", score, exportOptions);
      }
      exportOptions.partition = partition;
    }
    for (File entry : directory.listFiles()) {
      String ext = new Filename(entry).extension();
      if (ext.equals("bat") || ext.equals("log") || ext.equals("svg") || ext.equals("png")) {
        System.out.println("delete " + entry);
        entry.delete();
      }
    }
    Encoding.MUSIC_MXL.putScore(directory, filename.title(), score, exportOptions);
    if (compress)
      try {
        ZipDirectory.of(directory, filename.withExtension("zip"));
        System.out.println("delete files in " + directory);
        DeleteDirectoryWrap.of(directory, 1, max_count);
      } catch (Exception myException) {
        myException.printStackTrace();
      }
  }

  @Override
  protected Set<ExportParam> getExportParams() {
    return EnumSet.of(ExportParam.PARTITION, ExportParam.PARTIAL, ExportParam.COLOR, ExportParam.INDEX, ExportParam.CHORD, ExportParam.LYRIC);
  }
}
