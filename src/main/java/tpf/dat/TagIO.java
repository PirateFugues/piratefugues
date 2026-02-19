// code by jph
package tpf.dat;

import java.io.File;
import java.util.List;
import java.util.function.Function;

import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.enc.Encodings;
import ch.alpine.sonata.enc.ScoreIO;
import ch.alpine.sonata.scr.Score;
import ch.alpine.tensor.ext.Cache;
import ch.alpine.tensor.ext.Serialization;
import tpf.cfg.GlobalSwitch;

public enum TagIO {
  ;
  private static final Function<Tag, Score> CACHE = Cache.of(TagIO::_read, GlobalSwitch.GLOBAL.cacheMaxSize);

  public static Score read(Tag tag) {
    Encoding encoding = tag.getEncoding();
    try {
      return encoding.equals(Encoding.NATIVE) //
          ? _read(encoding, tag.file)
          : Serialization.copy(CACHE.apply(tag));
    } catch (Exception exception) {
      throw new RuntimeException(exception);
    }
  }

  /** @param tag
   * @return Score with voices flattened */
  private static Score _read(Tag tag) {
    return _read(tag.getEncoding(), tag.file);
  }

  public static List<Score> reads(File file) {
    Encoding encoding = Encodings.INSTANCE.getEncoding(file.toPath()).filter(Encoding::isImportable).orElseThrow();
    if (encoding.equals(Encoding.MUSIC_XML) || encoding.equals(Encoding.MUSIC_XML))
      return null;
    return List.of(_read(encoding, file));
  }

  private static Score _read(Encoding encoding, File file) {
    Score score = ScoreIO.read(encoding, file.toPath());
    TagDatabases.report(encoding, score);
    return score;
  }
}
