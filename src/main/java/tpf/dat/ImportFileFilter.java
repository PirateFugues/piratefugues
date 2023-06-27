// code by jph
package tpf.dat;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import javax.swing.filechooser.FileFilter;

import eng.enc.Encoding;
import sys.Filename;
import tpf.ThePirateFugues;

public class ImportFileFilter extends FileFilter implements java.io.FileFilter {
  private static final Map<String, Encoding> MAP = new HashMap<>();
  static {
    for (Encoding encoding : Encoding.IMPORTABLE)
      encoding.extensions().stream().forEach(extension -> MAP.put(extension, encoding));
    MAP.put("midi", Encoding.MIDI);
  }

  private static String getMarker(File file) {
    return new Filename(file).extension().toLowerCase();
  }

  public static Encoding getEncoding(File file) {
    Encoding encoding = MAP.get(getMarker(file));
    if (encoding == null)
      throw new RuntimeException("format unknown " + file);
    return encoding;
  }

  public static boolean static_accept(File file) {
    return Objects.nonNull(file) //
        && MAP.containsKey(getMarker(file));
  }

  // ---
  @Override
  public boolean accept(File file) {
    return static_accept(file);
  }

  @Override
  public String getDescription() {
    return ThePirateFugues.class.getSimpleName() + " importable files";
  }
}
