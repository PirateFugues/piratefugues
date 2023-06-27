// code by jph
package tpf.enc.ly;

import java.io.File;
import java.util.EnumSet;
import java.util.Set;

import eng.scr.Score;
import sys.Filename;
import tpf.enc.AbstractFormat;
import tpf.enc.DiatonicPrecision;
import tpf.enc.ExportOptions;
import tpf.enc.ExportParam;
import tpf.utl.ext.Lilypond;

public final class LilypondFormat extends AbstractFormat implements DiatonicPrecision {
  public static boolean delete_old = true;
  public static boolean pdf = true; // bad design
  public static boolean png = true; // bad design

  /** generates single .ly file (without further processing to pdf etc.)
   * 
   * @param file
   * @param score
   * @param exportOptions
   * @return
   * @throws Exception */
  public static File putFile(File file, final Score score, ExportOptions exportOptions) throws Exception {
    LilypondWriter lilypondWriter = new LilypondWriter(new LilypondHeader());
    {
      LilypondScore lilypondScore = new LilypondScore(score, exportOptions);
      lilypondWriter.tocItem(score);
      lilypondWriter.append(lilypondScore);
    }
    File lyFile = new Filename(file).withExtension("ly");
    lilypondWriter.toFile(lyFile);
    return lyFile;
  }

  @Override
  protected void put(File file, Score score, ExportOptions exportOptions) throws Exception {
    file.mkdir();
    Filename filename = new Filename(file);
    File lyFile = putFile(new File(file, filename.title() + ".ly"), score, exportOptions);
    Lilypond lilypond = new Lilypond(lyFile);
    lilypond.delete_old = delete_old;
    lilypond.pdf = pdf;
    lilypond.png = png;
    lilypond.compile(); // ideally the compilation process should happen in a separate thread with
                        // a queue
  }

  @Override
  protected Set<ExportParam> getExportParams() {
    // allOf
    return EnumSet.of(ExportParam.PARTITION, ExportParam.PARTIAL, ExportParam.COLOR, ExportParam.INDEX, ExportParam.CHORD, ExportParam.LYRIC);
  }
}
