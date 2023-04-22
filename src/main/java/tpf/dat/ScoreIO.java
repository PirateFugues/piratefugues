// code by jph
package tpf.dat;

import java.io.File;
import java.util.Collections;
import java.util.List;

import sys.Filename;
import tpf.enc.Encoding;
import tpf.enc.ExportOptions;
import tpf.eng.mus.Score;

public class ScoreIO {
  /** @param tag
   * @return Score with voices flattened */
  public static Score read(Tag tag) { // throws Exception
    Encoding encoding = tag.getEncoding();
    Score score = null;
    try {
      score = encoding.getScore(tag.file);
      TagDatabases.report(tag, score);
      return score;
    } catch (Exception myException) {
      myException.printStackTrace();
    }
    throw new RuntimeException("fail " + tag);
  }

  public static Score read(File file) { // throws Exception
    return read(ImportFileFilter.getEncoding(file), file);
  }

  public static List<Score> reads(File file) { // throws Exception
    Encoding encoding = ImportFileFilter.getEncoding(file);
    if (encoding.equals(Encoding.MUSIC_XML) || encoding.equals(Encoding.MUSIC_XML)) {
      return null;
    }
    return Collections.singletonList(read(encoding, file));
  }

  public static Score read(Encoding encoding, File file) { // throws Exception
    try {
      Score score = encoding.getScore(file);
      TagDatabases.report(encoding, score);
      return score;
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    throw new RuntimeException("fail to import " + file);
  }

  // this function is obsolete as soon as Native format is hasDiatonicPrecision, since then no
  // tagDatabase is required
  // @Deprecated
  // public static Score readCache(Format myFormat, File myFile, Tag myTag) { // throws Exception
  // try {
  // Score myScore = myFormat.getScore(myFile);
  // TagDatabases.report(myTag, myScore);
  // return myScore;
  // } catch (Exception myException) {
  // myException.printStackTrace();
  // }
  // throw new RuntimeException("fail to import " + myFile);
  // }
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
