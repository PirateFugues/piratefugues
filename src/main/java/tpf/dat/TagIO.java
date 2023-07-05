// code by jph
package tpf.dat;

import java.io.File;
import java.util.List;

import ch.alpine.tensor.ext.Cache;
import eng.enc.Encoding;
import eng.enc.ImportFileFilter;
import eng.enc.ScoreIO;
import eng.scr.Score;
import tpf.cfg.GlobalSwitch;

public enum TagIO {
  ;
  // TODO TPF open to load from cache (for immutable operations)
  private static final Cache<Tag, Score> CACHE = Cache.of(TagIO::read, GlobalSwitch.GLOBAL.cacheMaxSize);

  /** @param tag
   * @return Score with voices flattened */
  public static Score read(Tag tag) {
    return read(tag.getEncoding(), tag.file);
  }

  public static List<Score> reads(File file) {
    Encoding encoding = ImportFileFilter.getEncoding(file);
    if (encoding.equals(Encoding.MUSIC_XML) || encoding.equals(Encoding.MUSIC_XML))
      return null;
    return List.of(read(encoding, file));
  }

  public static Score read(Encoding encoding, File file) {
    Score score = ScoreIO.read(encoding, file);
    TagDatabases.report(encoding, score);
    return score;
  }
}
