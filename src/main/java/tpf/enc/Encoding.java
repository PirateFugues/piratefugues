// code by jph
package tpf.enc;

import java.io.File;
import java.util.EnumSet;
import java.util.Set;

import javax.swing.ImageIcon;

import sys.gui.ComponentFactory;
import tpf.eng.mus.Score;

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
  MIDI(new MidiFormat(), "mid"), //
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
  ZIP(new ZipFormat(), "zip"), //
  ;

  // ---
  public static final Set<Encoding> EXPORTABLE = EnumSet.of(MUSIC_MXL, MUSIC_XML, MIDI, LILYPOND, HTML, MATLAB, ZIP);
  public static final Set<Encoding> IMPORTABLE = EnumSet.of(NATIVE, MUSEDATA, STAGE1, STAGE2, MUSIC_MXL, MUSIC_XML, MIDI, KERN);
  // ---
  private final AbstractFormat abstractFormat;
  public final String appendix;
  public final ImageIcon imageIcon = ComponentFactory.getIcon("format" + File.separator + "icon." + name().toLowerCase() + ".png");

  private Encoding(AbstractFormat abstractFormat, String appendix) {
    this.abstractFormat = abstractFormat;
    this.appendix = appendix.toLowerCase();
  }

  /** @param file is complete filename
   * @return */
  public Score getScore(File file) throws Exception {
    if (file.exists())
      return abstractFormat.get(file);
    throw new Exception("file does not exist: " + file);
  }

  public final File getFile(File directory, String title) {
    return new File(directory, title + (appendix.isEmpty() ? "" : '.' + appendix));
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
}
