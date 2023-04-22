// code by jph
package tpf.enc;

import java.io.File;
import java.util.EnumSet;
import java.util.Set;

import javax.sound.midi.MidiSystem;
import javax.sound.midi.Sequence;

import mid.Midi;
import sys.Filename;
import tpf.eng.mus.Score;
import tpf.mid.seq.MidiListings;
import tpf.mid.seq.MidiSequence;
import tpf.mid.seq.VoicedSequence;

/** Support for MIDI format type 1.
 * 
 * MIDI files are not necessarily voice encoded. At any tick there can be multiple events and messages.
 * 
 * In order to successfully read a MIDI file, the class requires each voice to occupy a separate channel.
 * 
 * For instance NOTE_ON|0x02 has channel 2. The distribution of these events to the tracks has no effect on the score.
 * 
 * This limitation ensures that identical notes can be started and stopped across all voices, at any tick.
 * 
 * To properly convert a MIDI file to a {@link Score}, a '.properties' file is required with the following information: title, comment, keyMode, division
 * optional: keySignature, quarter, bpm
 * 
 * Books encoded in midi include Bach_Canons, Bach_Cellosuite, Bach_Goldberg, Bach_Flute, Bach_Lute, Bach_Violin
 * 
 * {@link MidiFormat} does not make use of {@link ExportOptions}. All voices and text are exported. */
public class MidiFormat extends AbstractFormat {
  /** invokes MidiSystem::write for file type 1
   * 
   * @param sequence
   * @param file
   * @throws Exception */
  public static void write(Sequence sequence, File file) throws Exception {
    MidiSystem.write(sequence, Midi.SUPPORTED_FILETYPE, file);
  }

  /** @param file recommended with extension ".mid"
   * @param score
   * @param exportOptions
   * @throws Exception */
  public static void putFile(File file, Score score, ExportOptions exportOptions) throws Exception {
    MidiSequence midiSequence = new VoicedSequence(score, score.voices);
    midiSequence.setText(exportOptions.lyric);
    Sequence mySequence = MidiSequence.createFrom(midiSequence);
    write(mySequence, file);
  }

  @Override
  protected void put(File file, Score score, ExportOptions exportOptions) throws Exception {
    final Filename filename = new Filename(file);
    File output = filename.withExtension("mid");
    putFile(output, score, exportOptions);
    // ---
    new MidiProperties(filename.withExtension("properties")).storeForMidiFormat(score);
    // ---
    MidiListings.defaultExportHtml(output);
  }

  @Override
  protected Score get(File file) throws Exception {
    return new MidiScoreReader().get(file);
  }

  @Override
  public boolean extraAcceptCondition(File root, String string) {
    return new Filename(new File(root, string)).withExtension("properties").exists();
  }

  @Override
  protected Set<ExportParam> getExportParams() {
    return EnumSet.of(ExportParam.LYRIC);
  }
}
