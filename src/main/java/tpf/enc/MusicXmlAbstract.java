// code by jph
package tpf.enc;

import java.io.InputStream;
import java.util.EnumSet;
import java.util.Set;

import tpf.enc.adv.MusicXmlReader;
import tpf.eng.mus.Score;

/** provides common functionality for MusicXML based encoding */
abstract class MusicXmlAbstract extends AbstractFormat implements DiatonicPrecision {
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
