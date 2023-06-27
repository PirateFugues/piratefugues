// code by jph
package tpf.dat;

import java.io.File;
import java.util.List;

import ch.alpine.tensor.ext.Cache;
import eng.enc.Encoding;
import eng.enc.api.ExportOptions;
import eng.scr.Score;
import sys.Filename;
import tpf.cfg.GlobalSwitch;

public enum ScoreIO {
  ;
  // TODO TPF open to load from cache (for immutable operations)
  private static final Cache<Tag, Score> CACHE = Cache.of(ScoreIO::read, GlobalSwitch.GLOBAL.cacheMaxSize);

  /** @param tag
   * @return Score with voices flattened */
  public static Score read(Tag tag) {
    return read(tag.getEncoding(), tag.file);
  }

  public static Score read(File file) {
    return read(ImportFileFilter.getEncoding(file), file);
  }

  public static List<Score> reads(File file) {
    Encoding encoding = ImportFileFilter.getEncoding(file);
    if (encoding.equals(Encoding.MUSIC_XML) || encoding.equals(Encoding.MUSIC_XML))
      return null;
    return List.of(read(encoding, file));
  }

  public static Score read(Encoding encoding, File file) {
    try {
      Score score = encoding.getScore(file);
      TagDatabases.report(encoding, score);
      return score;
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    throw new RuntimeException("fail to import " + file);
  }

  public static File write(Encoding encoding, File directory, String title, Score score, ExportOptions exportOptions) {
    return encoding.putScore(directory, title, score, exportOptions);
  }

  /** @param file extension determines {@link Encoding}
   * @param score
   * @param exportOptions */
  public static File write(File file, Score score, ExportOptions exportOptions) {
    return write(ImportFileFilter.getEncoding(file), file.getParentFile(), new Filename(file).title(), score, exportOptions);
  }

  public static File write(File file, Score score) {
    return write(ImportFileFilter.getEncoding(file), file.getParentFile(), new Filename(file).title(), score, new ExportOptions(score));
  }

  /** removes blank-space, and non-letter characters
   * 
   * @param string
   * @return letter, digits, and '_' in myString */
  public static String reduce(String string) {
    return string.replaceAll("\\W", "");
  }
}
