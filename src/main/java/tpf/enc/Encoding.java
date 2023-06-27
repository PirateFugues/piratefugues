// code by jph
package tpf.enc;

import java.io.File;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import javax.swing.ImageIcon;

import ch.alpine.tensor.ext.Integers;
import eng.gui.ComponentFactory;
import eng.scr.Score;
import tpf.enc.htm.HtmlFormat;
import tpf.enc.krn.KernFormat;
import tpf.enc.ly.LilypondFormat;
import tpf.enc.md.MusedataReader;
import tpf.enc.mid.MidiFormat;
import tpf.enc.mxl.MusicMxlFormat;
import tpf.enc.mxl.MusicXmlFormat;
import tpf.enc.nvm.NativeFormat;
import tpf.enc.st.Stage1Reader;
import tpf.enc.st.Stage2Reader;

// {Native=4453, MUSEDATA=123, STAGE1=1425, STAGE2=1423, MUSIC_MXL=148, MUSIC_XML=49, MIDI=96, KERN=472}
public enum Encoding {
  /** {@link NativeFormat} is the default score format of {@link PirateFugues}
   * the score database contains at least 4450 scores in native format */
  NATIVE(new NativeFormat(), "nvm"), //
  /** the score database contains at least 120 scores in native format */
  MUSEDATA(new MusedataReader(), "md"), //
  /** the score database contains at least 1425 scores in native format */
  STAGE1(new Stage1Reader(), "st1"), //
  /** the score database contains at least 1423 scores in native format */
  STAGE2(new Stage2Reader(), "st2"), //
  /** {@link MusicMxlFormat} is zip compressed output of {@link MusicXmlFormat}
   * the score database contains at least 148 scores in mxl format */
  MUSIC_MXL(new MusicMxlFormat(), "mxl"), //
  /** {@link MusicXmlFormat} is suitable for score import and export with Finale and Sibelius
   * the score database contains at least 148 scores in xml format */
  MUSIC_XML(new MusicXmlFormat(), "xml"), //
  /** {@link MidiFormat} assigns each voice to a separate channel
   * the score database contains at least 148 scores in midi format */
  MIDI(new MidiFormat(), "mid", "midi"), //
  /** ScriptHumdrum
   * the score database contains at least 472 scores in kern format */
  KERN(new KernFormat(), "krn"), //
  /** {@link LilypondFormat} is an open-source <i>Einbahnstrassen</i>-format for superb score rendering */
  LILYPOND(new LilypondFormat(), ""), //
  /** {@link HtmlFormat} for score view in Firefox or Chrome */
  HTML(new HtmlFormat(), ""),
  /** {@link MatlabFormat} is intended for bulk statistical analysis */
  MATLAB(new MatlabFormat(), "m"),
  /** {@link ZipFormat} bundles several other {@link AbstractFormat}s into a zip file */
  ZIP(new ZipFormat(), "zip");

  public static final Set<Encoding> EXPORTABLE = EnumSet.of(MUSIC_MXL, MUSIC_XML, MIDI, LILYPOND, HTML, MATLAB, ZIP);
  public static final Set<Encoding> IMPORTABLE = EnumSet.of(NATIVE, MUSEDATA, STAGE1, STAGE2, MUSIC_MXL, MUSIC_XML, MIDI, KERN);
  // ---
  private final AbstractFormat abstractFormat;
  private final List<String> extensions;
  public final ImageIcon imageIcon = ComponentFactory.getIcon("format/icon." + name().toLowerCase() + ".png");

  private Encoding(AbstractFormat abstractFormat, String... extension) {
    this.abstractFormat = abstractFormat;
    extensions = Stream.of(extension).toList();
    Integers.requireLessEquals(1, extensions.size());
  }

  /** @param file is complete filename
   * @return */
  public Score getScore(File file) throws Exception {
    if (file.exists())
      return abstractFormat.get(file);
    throw new RuntimeException("file does not exist: " + file);
  }

  public final File getFile(File directory, String title) {
    return new File(directory, title + (extensions.isEmpty() ? "" : '.' + extension()));
  }

  public File putScore(File directory, String title, Score score, ExportOptions exportOptions) {
    File file = getFile(directory, title);
    putScore(file, score, exportOptions);
    return file;
  }

  private final void putScore(File file, Score score, ExportOptions exportOptions) {
    try {
      abstractFormat.put(file, score, exportOptions);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  /** @return hint if {@link ExportOptions} should be defined before exporting */
  public boolean usesExportOptions() {
    return abstractFormat.useExportOptionsHint();
  }

  public Set<ExportParam> getExportParams() {
    return abstractFormat.getExportParams();
  }

  public boolean hasDiatonicPrecision() {
    return abstractFormat instanceof DiatonicPrecision;
  }

  public boolean hasTempoDatabaseRequest() {
    return abstractFormat instanceof TempoDatabaseRequest;
  }

  public boolean hasKeyModeDatabaseRequest() {
    return abstractFormat instanceof KeyModeDatabaseRequest;
  }

  /** @return preferred extension for encoding */
  public String extension() {
    return extensions.get(0);
  }

  /** @return immutable list */
  public List<String> extensions() {
    return extensions;
  }
}
