// code by jph
package tpf.dat;

import java.io.File;
import java.util.List;
import java.util.function.Function;

import ch.alpine.tensor.ext.Cache;
import eng.enc.Encoding;
import eng.enc.ImportFileFilter;
import eng.enc.ScoreIO;
import eng.scr.Score;
import tpf.cfg.GlobalSwitch;

public enum TagIO {
  ;
  // TODO TPF this version of score should be immutable
  private static final Function<Tag, Score> CACHE = Cache.of(TagIO::_read, GlobalSwitch.GLOBAL.cacheMaxSize);

  public static Score read(Tag tag) {
    Encoding encoding = tag.getEncoding();
    return encoding.equals(Encoding.NATIVE) //
        ? _read(encoding, tag.file)
        : CACHE.apply(tag);
  }

  /** @param tag
   * @return Score with voices flattened */
  private static Score _read(Tag tag) {
    return _read(tag.getEncoding(), tag.file);
  }

  public static List<Score> reads(File file) {
    Encoding encoding = ImportFileFilter.getEncoding(file);
    if (encoding.equals(Encoding.MUSIC_XML) || encoding.equals(Encoding.MUSIC_XML))
      return null;
    return List.of(_read(encoding, file));
  }

  private static Score _read(Encoding encoding, File file) {
    Score score = ScoreIO.read(encoding, file);
    TagDatabases.report(encoding, score);
    return score;
  }
}
