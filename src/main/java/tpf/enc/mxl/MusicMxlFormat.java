// code by jph
package tpf.enc.mxl;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import eng.scr.Score;
import sys.Filename;
import tpf.enc.ExportOptions;

/** information about content is contained in
 * META-INF/container.xml (if present)
 * however, the implementation finds xml files in root directory */
public class MusicMxlFormat extends MusicXmlAbstract {
  @Override
  protected Score get(File file) throws Exception {
    Score score = null;
    try (ZipFile zipFile = new ZipFile(file)) {
      Enumeration<? extends ZipEntry> enumeration = zipFile.entries();
      int count = 0;
      while (enumeration.hasMoreElements()) {
        ZipEntry zipEntry = enumeration.nextElement();
        String string = zipEntry.getName();
        if (!zipEntry.isDirectory()) {
          int myInt = string.indexOf('/');
          if (myInt < 0 && string.toLowerCase().endsWith(".xml")) {
            score = fromStream(zipFile.getInputStream(zipEntry));
            ++count;
          }
        }
      }
      if (count != 1)
        throw new RuntimeException("contents=" + count);
    }
    return score;
  }

  @Override
  protected void put(File file, Score score, ExportOptions exportOptions) throws Exception {
    putScore(file, score, exportOptions);
  }

  /** @param file should have extension mxl
   * @param score
   * @param exportOptions
   * @throws Exception */
  static void putScore(File file, Score score, ExportOptions exportOptions) throws Exception {
    Filename filename = new Filename(file);
    try (ZipOutputStream zipOutputStream = new ZipOutputStream(new FileOutputStream(file))) {
      final String myString = filename.title() + ".xml";
      // ---
      zipOutputStream.putNextEntry(new ZipEntry("META-INF/container.xml"));
      zipOutputStream.write(container(myString).getBytes());
      zipOutputStream.closeEntry();
      // ---
      zipOutputStream.putNextEntry(new ZipEntry(myString));
      new MusicXmlWriter(zipOutputStream, score, exportOptions);
      zipOutputStream.closeEntry();
    }
  }

  private static String container(String myString) {
    return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" //
        + "<container>\n" //
        + " <rootfiles>\n" //
        + "  <rootfile full-path=\"" + myString + "\" media-type=\"application/vnd.recordare.musicxml+xml\"/>\n" //
        + " </rootfiles>\n" //
        + "</container>\n";
  }
}
