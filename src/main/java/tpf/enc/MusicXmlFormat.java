// code by jph
package tpf.enc;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

import tpf.enc.adv.MusicXmlWriter;
import tpf.eng.mus.Score;

/** MusicXML is for score interchange between music notation softwares.
 * Import and Export tested with
 * Finale 2014,
 * Sibelius 7.5,
 * MuseScore 2.0.3 */
class MusicXmlFormat extends MusicXmlAbstract {
  @Override
  protected Score get(File file) throws Exception {
    try (InputStream inputStream = new FileInputStream(file)) {
      return fromStream(inputStream);
    }
  }

  @Override
  protected void put(File file, Score score, ExportOptions exportOptions) throws Exception {
    try (OutputStream outputStream = new FileOutputStream(file)) {
      new MusicXmlWriter(outputStream, score, exportOptions);
    }
  }
}
