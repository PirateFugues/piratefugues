// code by jph
package tpf.enc.mxl;

import java.io.InputStream;
import java.util.EnumSet;
import java.util.Set;

import eng.scr.Score;
import tpf.enc.AbstractFormat;
import tpf.enc.DiatonicPrecision;
import tpf.enc.ExportParam;

/** provides common functionality for MusicXML based encoding */
public abstract class MusicXmlAbstract extends AbstractFormat implements DiatonicPrecision {
  protected static Score fromStream(InputStream inputStream) throws Exception {
    MusicXmlReader musicXmlReader = new MusicXmlReader();
    musicXmlReader.read(inputStream);
    return musicXmlReader.getScore();
  }

  @Override
  protected final Set<ExportParam> getExportParams() {
    return EnumSet.of(ExportParam.PARTITION, ExportParam.CHORD, ExportParam.LYRIC);
  }
}
